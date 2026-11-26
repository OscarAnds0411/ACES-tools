package com.validador.aces.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.validador.aces.comparison.ComplianceCalculator;
import com.validador.aces.comparison.ProductLineSummary;
import com.validador.aces.models.ComparisonResult;

/**
 * Panel de estadísticas detalladas de compliance por línea de producto.
 *
 * <p>Se actualiza automáticamente cada vez que se muestra: utiliza un
 * {@link ComponentAdapter} que llama a {@link #refresh()} cuando el panel
 * se vuelve visible, leyendo los resultados almacenados en
 * {@link MainWindow#getLastComparisonResults()}.</p>
 *
 * <p>La tabla solo muestra líneas de producto con al menos un atributo
 * faltante (ordenadas de menor a mayor compliance), seguidas de un
 * resumen de las líneas con 100 % de compliance para no saturar la UI
 * con decenas de miles de filas.</p>
 */
public class StatisticsPanel extends JPanel {

    public static final String CARD_NAME = "STATISTICS";

    private static final int MAX_ROWS = 5_000;

    private final MainWindow window;
    private final ComplianceCalculator calculator = new ComplianceCalculator();

    private final DefaultTableModel tableModel;
    private final JTable            table;
    private final JLabel            lblTitle;
    private final JLabel            lblSummary;
    private final JTextArea         detailArea = new JTextArea();
    private Map<String, ProductLineSummary> summaries = new java.util.LinkedHashMap<>();

    // ── Constructor ───────────────────────────────────────────────────────

    public StatisticsPanel(MainWindow window) {
        this.window = window;
        window.registerPanel(CARD_NAME, this);

        tableModel = new DefaultTableModel(
            new String[]{"Línea de Producto", "Aplicaciones", "Requeridos (x/y)",
                         "Compliance %", "Atributos opcionales", "N° de parte con faltantes"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table    = buildTable();
        lblTitle = buildHeaderLabel();
        lblSummary = new JLabel("—");
        lblSummary.setFont(MainWindow.font(Font.PLAIN, 12));
        lblSummary.setForeground(MainWindow.MID_GRAY);

        setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(buildNorth(),            BorderLayout.NORTH);
        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setFont(MainWindow.font(Font.PLAIN, 12));
        detailArea.setForeground(MainWindow.MINE_SHAFT);
        detailArea.setBorder(BorderFactory.createEmptyBorder(
            MainWindow.px(12), MainWindow.px(14), MainWindow.px(12), MainWindow.px(14)));
        detailArea.setText("Seleccione una línea de producto para ver su resumen y los números de parte con faltantes.");
        add(buildCenter(),           BorderLayout.CENTER);
        add(buildSouth(),            BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });

        // ── Auto-refresh al hacerse visible ──────────────────────────────
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { refresh(); }
        });
    }

    // ── Refresh ───────────────────────────────────────────────────────────

    /** Recarga la tabla con los últimos resultados de auditoría disponibles. */
    public void refresh() {
        Map<String, List<ComparisonResult>> byLine = window.getLastComparisonResults();
        tableModel.setRowCount(0);

        if (byLine == null || byLine.isEmpty()) {
            lblTitle.setText("Sin resultados — ejecute una auditoría primero.");
            lblSummary.setText("");
            // No dejar a la vista el detalle de una auditoría anterior
            summaries = new java.util.LinkedHashMap<>();
            detailArea.setText("Seleccione una línea de producto para ver su resumen y los números de parte con faltantes.");
            return;
        }

        summaries = calculator.summarizeByProductLine(byLine);

        // Ordenar por compliance ascendente (N/A al final)
        List<ProductLineSummary> sorted = new ArrayList<>(summaries.values());
        sorted.sort((x, y) -> Double.compare(
            x.isApplicable() ? x.getCompliancePercentage() : Double.MAX_VALUE,
            y.isApplicable() ? y.getCompliancePercentage() : Double.MAX_VALUE));

        int incomplete = 0, na = 0, withGaps = 0;
        int shown = Math.min(sorted.size(), MAX_ROWS);
        for (int i = 0; i < sorted.size(); i++) {
            ProductLineSummary m = sorted.get(i);
            if (!m.isApplicable()) na++;
            else if (!m.hasAllRequired()) incomplete++;
            if (!m.getPartNumbersWithGaps().isEmpty()) withGaps++;
            if (i < shown) {
                tableModel.addRow(new Object[]{
                    m.getProductLineName(),
                    m.getApplicationCount(),
                    m.getRequiredFraction(),
                    m.getComplianceLabel(),
                    m.getOptionalAttributesText(),
                    m.getPartNumbersWithGaps().size() + " de " + m.getPartNumberCount()
                });
            }
        }

        lblTitle.setText(incomplete == 0
            ? "✔  Todas las líneas con atributos requeridos los contienen completos."
            : fmt(incomplete) + " líneas no contienen todos sus atributos requeridos");
        lblTitle.setForeground(incomplete == 0 ? MainWindow.SCI_BLUE : MainWindow.MINE_SHAFT);
        lblSummary.setText(fmt(sorted.size()) + " líneas auditadas; "
            + fmt(withGaps) + " con números de parte a los que les falta algún atributo"
            + (na > 0 ? "; " + fmt(na) + " sin atributos requeridos (N/A)." : "."));

        if (!sorted.isEmpty()) table.setRowSelectionInterval(0, 0);
    }

    /** Muestra la frase de auditoría y los números de parte con faltantes de la línea seleccionada. */
    private void showDetail() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        ProductLineSummary m = summaries.get((String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0));
        if (m == null) return;

        StringBuilder sb = new StringBuilder(m.describe()).append("\n\n");
        int limit = 500, n = 0;
        for (Map.Entry<String, ProductLineSummary.PartNumberGap> e : m.getPartNumbersWithGaps().entrySet()) {
            if (n++ >= limit) {
                sb.append("… y ").append(fmt(m.getPartNumbersWithGaps().size() - limit))
                  .append(" más (todos están en el reporte Excel).\n");
                break;
            }
            sb.append(e.getKey());
            if (!e.getValue().getMissingRequired().isEmpty())
                sb.append("  |  requeridos faltantes: ").append(String.join(", ", e.getValue().getMissingRequired()));
            if (!e.getValue().getMissingOptional().isEmpty())
                sb.append("  |  opcionales faltantes: ").append(String.join(", ", e.getValue().getMissingOptional()));
            sb.append('\n');
        }
        detailArea.setText(sb.toString());
        detailArea.setCaretPosition(0);
    }

    // ── Layout ────────────────────────────────────────────────────────────

    private JPanel buildNorth() {
        JPanel info = new JPanel(new BorderLayout(0, MainWindow.px(2)));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(MainWindow.px(14), MainWindow.px(18), 0, 0));
        info.add(lblTitle,   BorderLayout.NORTH);
        info.add(lblSummary, BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.setBorder(BorderFactory.createEmptyBorder(
            MainWindow.px(24), MainWindow.px(28), MainWindow.px(16), MainWindow.px(28)));
        north.add(Ui.pageHeader("Estadísticas por línea de producto",
            "Compliance de atributos requeridos, de menor a mayor"), BorderLayout.NORTH);
        north.add(info, BorderLayout.CENTER);
        return north;
    }

    /** Tabla arriba y detalle de la línea seleccionada abajo, cada uno en su tarjeta. */
    private JPanel buildCenter() {
        JLabel detailTitle = new JLabel("Detalle de la línea seleccionada");
        detailTitle.setFont(MainWindow.font(Font.BOLD, 12));
        detailTitle.setForeground(MainWindow.MID_GRAY);
        detailTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.RULE),
            BorderFactory.createEmptyBorder(
                MainWindow.px(10), MainWindow.px(14), MainWindow.px(10), MainWindow.px(14))));

        JScrollPane detailScroll = new JScrollPane(detailArea);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        Ui.Card detailCard = new Ui.Card(null, MainWindow.px(3), MainWindow.px(3));
        detailCard.add(detailTitle,  BorderLayout.NORTH);
        detailCard.add(detailScroll, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            Ui.tableCard(table, null), detailCard);
        split.setResizeWeight(0.62);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        // Divisor plano (sin el relieve de Nimbus): el hueco entre tarjetas basta para indicarlo
        javax.swing.plaf.basic.BasicSplitPaneUI splitUi = new javax.swing.plaf.basic.BasicSplitPaneUI();
        split.setUI(splitUi);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        split.setDividerSize(MainWindow.px(12));
        split.setContinuousLayout(true);
        splitUi.getDivider().setBorder(BorderFactory.createEmptyBorder());
        splitUi.getDivider().setBackground(Ui.BG);
        splitUi.getDivider().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.N_RESIZE_CURSOR));

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(
            0, MainWindow.px(28) - Ui.Card.shadow(), MainWindow.px(18), MainWindow.px(28) - Ui.Card.shadow()));
        body.add(split, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildSouth() {
        JButton btnBack = new Ui.Button("←  Volver a resultados", Ui.Kind.OUTLINE, MainWindow.SCI_BLUE);
        btnBack.addActionListener(e -> window.showCard(MainWindow.CARD_RESULTS));
        return ValidationPanel.actionBar(btnBack, null, null);
    }

    // ── Tabla ─────────────────────────────────────────────────────────────

    private JTable buildTable() {
        JTable t = new JTable(tableModel);
        Ui.styleTable(t);

        t.getColumnModel().getColumn(0).setPreferredWidth(MainWindow.px(280));
        t.getColumnModel().getColumn(1).setPreferredWidth(MainWindow.px(110));
        t.getColumnModel().getColumn(2).setPreferredWidth(MainWindow.px(130));
        t.getColumnModel().getColumn(3).setPreferredWidth(MainWindow.px(120));
        t.getColumnModel().getColumn(4).setPreferredWidth(MainWindow.px(240));
        t.getColumnModel().getColumn(5).setPreferredWidth(MainWindow.px(190));

        // Colorear columna Compliance %
        Ui.CellRenderer compRenderer = new Ui.CellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                if (!sel && val != null) {
                    String txt = val.toString();
                    double v = parseCompliance(txt);
                    setForeground("N/A".equals(txt) ? MainWindow.MID_GRAY
                                : v < 50 ? MainWindow.C_ERROR
                                : v < 100 ? MainWindow.FLUSH_ORANGE
                                : MainWindow.SCI_BLUE);
                }
                setFont(MainWindow.font(Font.BOLD, 12));
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                return this;
            }
        };
        compRenderer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        t.getColumnModel().getColumn(3).setCellRenderer(compRenderer);

        Ui.CellRenderer centerRenderer = new Ui.CellRenderer();
        centerRenderer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        t.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        t.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        t.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        return t;
    }

    private static JLabel buildHeaderLabel() {
        JLabel l = new JLabel("Ejecute una auditoría para ver las estadísticas.");
        l.setFont(MainWindow.font(Font.BOLD, 12));
        l.setForeground(MainWindow.MID_GRAY);
        return l;
    }

    // ── Utilidades ────────────────────────────────────────────────────────

    private static double parseCompliance(String s) {
        if (s == null) return 0;
        try { return Double.parseDouble(s.replace("%", "").replace(",", ".").trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private static String fmt(int n) {
        return NumberFormat.getNumberInstance(new Locale("es", "ES")).format(n);
    }

}