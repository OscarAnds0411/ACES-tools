package com.validador.aces.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.validador.aces.comparison.Comparator;
import com.validador.aces.models.Application;
import com.validador.aces.models.Catalog;
import com.validador.aces.models.ComparisonResult;
import com.validador.aces.models.ValidationError;
import com.validador.aces.reporting.ExcelReportGenerator;
import com.validador.aces.validation.AttributeValidator;

/**
 * Panel de resultados de auditoría ACES.
 *
 * <p>Se activa cuando el usuario hace clic en "Ejecutar auditoría". Muestra:</p>
 * <ul>
 *   <li>Métricas agregadas: aplicaciones auditadas, compliance promedio,
 *       con errores, sin clasificar.</li>
 *   <li>Tabla con el detalle de atributos faltantes (una fila por error),
 *       limitada al máximo configurado en el diálogo de Configuración
 *       ({@link ConfigDialog#getMaxTableRows()}, por defecto 10 000) para no saturar la UI.</li>
 *   <li>Botón de exportación que genera el reporte Excel mediante
 *       {@link ExcelReportGenerator#generateAndWriteBatch}.</li>
 * </ul>
 */
public class ValidationPanel extends JPanel {

    // Estados internos del panel
    private static final String ST_IDLE    = "IDLE";
    private static final String ST_RUNNING = "RUNNING";
    private static final String ST_RESULTS = "RESULTS";

    private final MainWindow window;

    // ── Métricas ──────────────────────────────────────────────────────────
    private final JLabel metricTotal       = metric("—");
    private final JLabel metricCompliant   = metric("—");
    private final JLabel metricErrors      = metric("—");
    private final JLabel metricUnclassified= metric("—");
    private final JLabel metricAvg         = metric("—");

    // ── Tabla de errores ──────────────────────────────────────────────────
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private final JLabel            lblTableTitle = new JLabel();

    // ── Estado ────────────────────────────────────────────────────────────
    private final com.validador.aces.comparison.Comparator comparator = new com.validador.aces.comparison.Comparator("auditoria");
    private List<ComparisonResult>            lastResults;
    private Map<String, List<ComparisonResult>> lastByProductLine;

    // ── Paneles de estado ─────────────────────────────────────────────────
    private final JPanel  stateIdle;
    private final JPanel  stateRunning;
    private final JPanel  stateResults;
    private String        currentState = ST_IDLE;

    // ── Constructor ───────────────────────────────────────────────────────

    public ValidationPanel(MainWindow window) {
        this.window = window;
        window.registerPanel(MainWindow.CARD_RESULTS, this);
        window.getBtnRun().addActionListener(e -> {
            window.showCard(MainWindow.CARD_RESULTS);
            startValidation();
        });

        // Tabla
        tableModel = new DefaultTableModel(
            new String[]{"Aplicación", "Línea de Producto", "Atributo Faltante", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable();

        // Paneles de estado
        stateIdle    = buildIdlePanel();
        stateRunning = buildRunningPanel();
        stateResults = buildResultsPanel();

        setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(buildNorthBar(), BorderLayout.NORTH);
        add(stateIdle, BorderLayout.CENTER);

        // Si cambia el catálogo o el ACES, los resultados mostrados dejan de ser válidos
        window.addResultsInvalidatedListener(this::resetResults);
    }

    /**
     * Descarta los resultados de la auditoría anterior y vuelve al estado
     * inicial (tabla vacía, métricas ocultas, sin nada que exportar). Los
     * botones de carga están deshabilitados mientras corre una auditoría, así
     * que esto nunca se ejecuta con una auditoría en curso.
     */
    private void resetResults() {
        lastResults = null;
        lastByProductLine = null;
        tableModel.setRowCount(0);
        switchState(ST_IDLE);
    }

    // ── Layout ────────────────────────────────────────────────────────────

    /** Encabezado de la sección (claro, para no repetir la franja oscura del toolbar). */
    private JPanel buildNorthBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(
            MainWindow.px(24), MainWindow.px(28), MainWindow.px(16), MainWindow.px(28)));
        bar.add(Ui.pageHeader("Resultados de auditoría",
            "Atributos requeridos faltantes por aplicación"), BorderLayout.WEST);
        return bar;
    }

    private JPanel buildIdlePanel() {
        JLabel msg = new JLabel(
            "<html><center style='color:#6c6c6d'>"
            + "Cargue el catálogo y el archivo ACES,<br>"
            + "luego haga clic en <b>Ejecutar auditoría</b>."
            + "</center></html>", JLabel.CENTER);
        msg.setFont(MainWindow.font(Font.PLAIN, 13));

        JPanel col = Ui.column(MainWindow.px(520));
        col.add(Ui.card(null, msg).maxWidth(MainWindow.px(520)).fitHeight());

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Ui.page(col, null), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRunningPanel() {
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(MainWindow.px(360), MainWindow.px(10)));
        bar.setMaximumSize(new Dimension(MainWindow.px(360), MainWindow.px(10)));
        bar.setBorderPainted(false);

        JLabel lbl = new JLabel("Comparando aplicaciones…  Por favor espere.", JLabel.CENTER);
        lbl.setFont(MainWindow.font(Font.ITALIC, 13));
        lbl.setForeground(MainWindow.MID_GRAY);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.add(Box.createVerticalGlue());
        bar.setAlignmentX(CENTER_ALIGNMENT);
        lbl.setAlignmentX(CENTER_ALIGNMENT);
        inner.add(lbl);
        inner.add(Box.createVerticalStrut(MainWindow.px(18)));
        inner.add(bar);
        inner.add(Box.createVerticalGlue());

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildResultsPanel() {
        // ── Métricas: una tarjeta por indicador ───────────────────────────
        JPanel metricsRow = new JPanel(new GridLayout(1, 0, MainWindow.px(14), 0));
        metricsRow.setOpaque(false);
        metricsRow.add(metricBox("Total",            metricTotal,        MainWindow.MINE_SHAFT));
        metricsRow.add(metricBox("100% compliant",   metricCompliant,    MainWindow.SCI_BLUE));
        metricsRow.add(metricBox("Con errores",      metricErrors,       MainWindow.C_ERROR));
        metricsRow.add(metricBox("Sin clasificar",   metricUnclassified, MainWindow.MID_GRAY));
        metricsRow.add(metricBox("Compliance prom.", metricAvg,          MainWindow.FLUSH_ORANGE));

        // ── Tabla ─────────────────────────────────────────────────────────
        lblTableTitle.setFont(MainWindow.font(Font.BOLD, 12));
        lblTableTitle.setForeground(MainWindow.MID_GRAY);
        lblTableTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.RULE),
            BorderFactory.createEmptyBorder(
                MainWindow.px(12), MainWindow.px(14), MainWindow.px(12), MainWindow.px(14))));

        Ui.Card tableCard = Ui.tableCard(table, lblTableTitle);

        // ── Botones ───────────────────────────────────────────────────────
        JButton btnExport = new Ui.Button("Exportar reporte", Ui.Kind.PRIMARY);
        JButton btnStats  = new Ui.Button("Estadísticas",     Ui.Kind.OUTLINE, MainWindow.SCI_BLUE);
        JButton btnNew    = new Ui.Button("Nueva auditoría",  Ui.Kind.OUTLINE, MainWindow.SCI_BLUE);
        btnExport.setPreferredSize(new Dimension(MainWindow.px(190), MainWindow.px(40)));
        btnStats.setPreferredSize(new Dimension(MainWindow.px(150), MainWindow.px(40)));
        btnNew.setPreferredSize(new Dimension(MainWindow.px(160), MainWindow.px(40)));

        btnExport.addActionListener(e -> exportReport());
        btnStats.addActionListener(e -> window.showCard(StatisticsPanel.CARD_NAME));
        btnNew.addActionListener(e -> {
            window.showCard(MainWindow.CARD_WELCOME);
            window.setStatus("Listo para una nueva auditoría.");
        });

        // ── Composición ───────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, MainWindow.px(18)));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(
            0, MainWindow.px(28) - Ui.Card.shadow(), MainWindow.px(18), MainWindow.px(28) - Ui.Card.shadow()));
        body.add(metricsRow, BorderLayout.NORTH);
        body.add(tableCard,  BorderLayout.CENTER);

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(body,                                 BorderLayout.CENTER);
        p.add(actionBar(btnStats, btnNew, btnExport), BorderLayout.SOUTH);
        return p;
    }

    /** Barra inferior blanca: acciones secundarias a la izquierda y principal a la derecha. */
    static JPanel actionBar(JButton left1, JButton left2, JButton primary) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(MainWindow.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.CARD_BORDER),
            BorderFactory.createEmptyBorder(
                MainWindow.px(14), MainWindow.px(28), MainWindow.px(14), MainWindow.px(28))));
        java.util.List<java.awt.Component> lefts = new ArrayList<>();
        if (left1 != null) lefts.add(left1);
        if (left2 != null) lefts.add(left2);
        bar.add(Ui.buttonRow(FlowLayout.LEFT, lefts.toArray(new java.awt.Component[0])), BorderLayout.WEST);
        if (primary != null) bar.add(Ui.buttonRow(FlowLayout.RIGHT, primary), BorderLayout.EAST);
        return bar;
    }

    // ── Componentes de tabla ──────────────────────────────────────────────

    private JTable buildTable() {
        JTable t = new JTable(tableModel);
        Ui.styleTable(t);

        // Anchos de columna
        t.getColumnModel().getColumn(0).setPreferredWidth(MainWindow.px(300));
        t.getColumnModel().getColumn(1).setPreferredWidth(MainWindow.px(260));
        t.getColumnModel().getColumn(2).setPreferredWidth(MainWindow.px(200));
        t.getColumnModel().getColumn(3).setPreferredWidth(MainWindow.px(130));

        // Renderer que colorea la columna Estado
        Ui.CellRenderer statusRenderer = new Ui.CellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                String v = val != null ? val.toString() : "";
                if (!sel) {
                    if ("Faltante".equals(v))      setForeground(MainWindow.C_ERROR);
                    else if ("Sin clasificar".equals(v)) setForeground(MainWindow.MID_GRAY);
                    else setForeground(MainWindow.MINE_SHAFT);
                }
                setFont(MainWindow.font(Font.BOLD, 12));
                return this;
            }
        };
        t.getColumnModel().getColumn(3).setCellRenderer(statusRenderer);
        return t;
    }

    // ── Lógica de validación ──────────────────────────────────────────────

    private void startValidation() {
        switchState(ST_RUNNING);
        tableModel.setRowCount(0);
        window.setStatus("Ejecutando auditoría…  Por favor espere.");
        window.setButtonsEnabled(false);

        final Catalog            catalog = window.getLoadedCatalog();
        final List<Application>  apps    = window.getLoadedApplications();

        if (catalog == null || apps == null) {
            JOptionPane.showMessageDialog(window,
                "Cargue el catálogo y el archivo ACES antes de ejecutar la auditoría.",
                "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            switchState(ST_IDLE);
            window.setButtonsEnabled(true);
            return;
        }

        new SwingWorker<List<ComparisonResult>, Void>() {
            @Override
            protected List<ComparisonResult> doInBackground() {
                return comparator.compareAll(apps, catalog);
            }

            @Override
            protected void done() {
                try {
                    List<ComparisonResult> results = get();
                    buildResultsMap(results, apps);
                    populateUI(results, apps);
                    window.setLastComparisonResults(lastByProductLine);
                    com.validador.aces.models.AuditReport audit = comparator.getLastAuditReport();
                    if (audit != null) window.addAuditReport(audit);
                    switchState(ST_RESULTS);
                    window.setStatus("✔  Auditoría completada — " + fmt(results.size()) + " aplicaciones.", MainWindow.C_OK);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(window,
                        "Error durante la auditoría:\n\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error durante la auditoría.", MainWindow.C_ERROR);
                    switchState(ST_IDLE);
                } finally {
                    window.setButtonsEnabled(true);
                }
            }
        }.execute();
    }

    private void buildResultsMap(List<ComparisonResult> results, List<Application> apps) {
        lastResults = results;
        lastByProductLine = new LinkedHashMap<>();
        for (int i = 0; i < results.size(); i++) {
            String key = apps.get(i).getProductName();
            if (key == null || key.trim().isEmpty()) key = "(sin producto)";
            lastByProductLine.computeIfAbsent(key, k -> new ArrayList<>()).add(results.get(i));
        }
    }

    private void populateUI(List<ComparisonResult> results, List<Application> apps) {
        int total = results.size(), compliant = 0, withErrors = 0, unclassified = 0;
        double sumCompliance = 0;
        int applicableCount = 0;

        // Tope de filas de la tabla: se lee una vez por renderizado (no por fila)
        final int maxRows = ConfigDialog.getMaxTableRows();

        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            ComparisonResult r = results.get(i);
            boolean isUnclassified = !r.getWarnings().isEmpty() &&
                r.getWarnings().stream().anyMatch(w ->
                    AttributeValidator.PRODUCT_LINE_NOT_FOUND.equals(w.getCode()));

            if (isUnclassified) {
                unclassified++;
                if (rows.size() < maxRows) {
                    rows.add(new Object[]{
                        apps.get(i).getName(),
                        apps.get(i).getProductName() != null ? apps.get(i).getProductName() : "-",
                        "-",
                        "Sin clasificar"
                    });
                }
            } else if (!r.isApplicable()) {
                // Sin atributos requeridos: N/A, no cuenta en promedio ni en 100 % compliant
                continue;
            } else if (r.getErrorCount() > 0) {
                sumCompliance += r.getCompliancePercentage();
                applicableCount++;
                withErrors++;
                for (ValidationError err : r.getErrors()) {
                    if (!AttributeValidator.MISSING_REQUIRED_ATTRIBUTE.equals(err.getCode())) continue;
                    if (rows.size() < maxRows) {
                        rows.add(new Object[]{
                            apps.get(i).getName(),
                            err.getProductLine() != null ? err.getProductLine() : "-",
                            err.getAttributeName() != null ? err.getAttributeName() : "-",
                            "Faltante"
                        });
                    }
                }
            } else {
                sumCompliance += r.getCompliancePercentage();
                applicableCount++;
                compliant++;
            }
        }

        // Promedio solo sobre aplicaciones clasificadas y con atributos requeridos
        String avg = applicableCount > 0 ? String.format("%.1f%%", sumCompliance / applicableCount) : "N/A";

        // Métricas
        metricTotal.setText(fmt(total));
        metricCompliant.setText(fmt(compliant));
        metricErrors.setText(fmt(withErrors));
        metricUnclassified.setText(fmt(unclassified));
        metricAvg.setText(avg);

        // Tabla
        for (Object[] row : rows) tableModel.addRow(row);

        if (rows.isEmpty()) {
            lblTableTitle.setText("✔  Ningún atributo faltante — todas las aplicaciones clasificadas cumplen con los atributos requeridos.");
            lblTableTitle.setForeground(MainWindow.SCI_BLUE);
        } else {
            int shown = Math.min(rows.size(), maxRows);
            lblTableTitle.setText(fmt(shown) + " registros" +
                (rows.size() >= maxRows ? "  (mostrando primeros " + fmt(maxRows) + ")" : ""));
            lblTableTitle.setForeground(MainWindow.MID_GRAY);
        }
    }

    // ── Exportación ───────────────────────────────────────────────────────

    private void exportReport() {
        if (lastByProductLine == null || lastByProductLine.isEmpty()) {
            JOptionPane.showMessageDialog(window, "No hay resultados para exportar.",
                "Sin datos", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Sugerir nombre basado en el archivo ACES cargado
        File acesFile = window.getLoadedAcesFile();
        File defaultOut = acesFile != null
            ? ExcelReportGenerator.defaultReportFileFor(acesFile)
            : new File(System.getProperty("user.home"), "Reporte_Auditoria_ACES.xlsx");

        JFileChooser chooser = new JFileChooser(defaultOut.getParentFile());
        chooser.setDialogTitle("Guardar reporte de auditoría");
        chooser.setSelectedFile(defaultOut);
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo Excel (.xlsx)", "xlsx"));
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showSaveDialog(window) != JFileChooser.APPROVE_OPTION) return;

        File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase().endsWith(".xlsx"))
            outputFile = new File(outputFile.getAbsolutePath() + ".xlsx");

        // Nunca escribir el reporte encima del ACES de entrada
        if (ExcelReportGenerator.isSameFile(outputFile, acesFile)) {
            JOptionPane.showMessageDialog(window,
                "No se puede sobrescribir el archivo ACES original:\n" + acesFile.getAbsolutePath()
                    + "\n\nElija otro nombre para el reporte.",
                "Archivo no permitido", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Pedir confirmación antes de reemplazar un archivo existente (por defecto: Cancelar)
        if (outputFile.exists()) {
            Object[] options = {"Reemplazar", "Cancelar"};
            int choice = JOptionPane.showOptionDialog(window,
                "El archivo ya existe:\n" + outputFile.getAbsolutePath()
                    + "\n\n¿Desea reemplazarlo?",
                "Confirmar reemplazo", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[1]);
            if (choice != 0) return;
        }

        final File finalOut = outputFile;
        window.setStatus("Generando reporte Excel…");
        window.setButtonsEnabled(false);

        final Map<String, List<ComparisonResult>> snapshot = new LinkedHashMap<>(lastByProductLine);

        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                new ExcelReportGenerator().generateAndWriteBatch(snapshot, finalOut);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    window.setStatus("✔  Reporte generado: " + finalOut.getAbsolutePath(), MainWindow.C_OK);
                    JOptionPane.showMessageDialog(window,
                        "Reporte guardado correctamente en:\n" + finalOut.getAbsolutePath(),
                        "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(window,
                        "Error al exportar:\n\n" + describeExportError(cause != null ? cause : ex, finalOut),
                        "Error de exportación", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error al exportar el reporte.", MainWindow.C_ERROR);
                } catch (Exception ex) {
                    window.setStatus("✘  Error inesperado.", MainWindow.C_ERROR);
                } finally {
                    window.setButtonsEnabled(true);
                }
            }
        }.execute();
    }

    /**
     * Texto para el usuario cuando falla la exportación. Un acceso denegado al
     * reemplazar el destino suele significar que el reporte está abierto en otro
     * programa (p. ej. Excel); el mensaje original solo traería la ruta.
     */
    private static String describeExportError(Throwable cause, File out) {
        if (cause instanceof java.nio.file.AccessDeniedException) {
            return "No se pudo reemplazar el archivo. Puede estar abierto en otro programa "
                + "(por ejemplo Excel) o no tener permiso de escritura:\n" + out.getAbsolutePath()
                + "\n\nCierre el archivo e inténtelo de nuevo. El archivo existente no se modificó.";
        }
        String message = cause.getMessage();
        return message != null ? message : cause.getClass().getSimpleName();
    }

    // ── Cambio de estado ──────────────────────────────────────────────────

    private void switchState(String state) {
        if (state.equals(currentState)) return;
        remove(stateIdle); remove(stateRunning); remove(stateResults);
        switch (state) {
            case ST_IDLE:    add(stateIdle,    BorderLayout.CENTER); break;
            case ST_RUNNING: add(stateRunning, BorderLayout.CENTER); break;
            case ST_RESULTS: add(stateResults, BorderLayout.CENTER); break;
        }
        currentState = state;
        revalidate(); repaint();
    }

    // ── Fábrica de componentes ────────────────────────────────────────────

    private static JLabel metric(String text) {
        JLabel l = new JLabel(text, JLabel.LEFT);
        l.setFont(MainWindow.font(Font.BOLD, 24));
        l.setForeground(MainWindow.MINE_SHAFT);
        return l;
    }

    /** Tarjeta de indicador: etiqueta arriba, valor grande abajo, acento del color del valor. */
    private JPanel metricBox(String label, JLabel value, Color valueColor) {
        value.setForeground(valueColor);
        JLabel lbl = new JLabel(label.toUpperCase(new Locale("es", "ES")));
        lbl.setFont(MainWindow.font(Font.BOLD, 10));
        lbl.setForeground(MainWindow.MID_GRAY);

        JPanel inner = new JPanel(new BorderLayout(0, MainWindow.px(6)));
        inner.setOpaque(false);
        inner.add(lbl,   BorderLayout.NORTH);
        inner.add(value, BorderLayout.CENTER);

        Ui.Card box = new Ui.Card(valueColor, MainWindow.px(14), MainWindow.px(16));
        box.add(inner, BorderLayout.CENTER);
        return box;
    }

    private static String fmt(int n) {
        return NumberFormat.getNumberInstance(new Locale("es", "ES")).format(n);
    }
}