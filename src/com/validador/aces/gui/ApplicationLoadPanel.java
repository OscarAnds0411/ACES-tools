package com.validador.aces.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.validador.aces.models.Application;
import com.validador.aces.models.Catalog;
import com.validador.aces.parsers.ExcelApplicationParser;
import com.validador.aces.reporting.ExcelReportGenerator;

/**
 * Panel de carga del archivo ACES a auditar.
 *
 * <p>Flujo idéntico al de {@link CatalogLoadPanel}: selección de archivo,
 * detección automática de hojas, carga en background con {@link SwingWorker}
 * y card de resultados con métricas. Tras la carga exitosa el botón
 * "Ejecutar auditoría" del toolbar se habilita automáticamente.</p>
 */
public class ApplicationLoadPanel extends JPanel {

    private static File lastDir = null;

    private final MainWindow window;
    private File   selectedFile  = null;
    private String selectedSheet = null;
    /** Ya se leyeron los nombres de hoja del archivo elegido. */
    private boolean sheetsReady  = false;
    /** Hoja del ACES cargado en la sesión (null si no hay ninguno). */
    private String loadedSheet   = null;
    /**
     * true mientras el propio panel descarta el ACES para cargar la selección actual
     * (otra hoja o el mismo archivo): en ese caso se conserva la selección.
     */
    private boolean discardingForReload = false;

    private final JTextField        pathField;
    private final JButton           btnBrowse;
    private final JButton           btnLoad;
    private final JComboBox<String> sheetCombo;
    private final JPanel            sheetSection;
    private final JLabel            sheetStatus;

    private final JPanel resultCard;
    private final JLabel lblResultTitle;
    private final JLabel lblApps;
    private final JLabel lblSheet;
    private final JLabel lblSkipped;

    private static final int ROW_H = MainWindow.px(38);

    // ── Constructor ───────────────────────────────────────────────────────

    public ApplicationLoadPanel(MainWindow window) {
        this.window = window;
        window.registerPanel(MainWindow.CARD_ACES, this);
        window.getBtnAces().addActionListener(e -> window.showCard(MainWindow.CARD_ACES));

        pathField    = buildPathField();
        btnBrowse    = buildBrowseBtn();
        btnLoad      = buildLoadBtn();
        sheetCombo   = buildSheetCombo();
        sheetStatus  = new JLabel("Leyendo hojas…");
        sheetStatus.setFont(MainWindow.font(Font.ITALIC, 11));
        sheetStatus.setForeground(MainWindow.MID_GRAY);
        sheetSection = buildSheetSection();
        sheetSection.setVisible(false);

        lblResultTitle = new JLabel();
        lblApps        = new JLabel();
        lblSheet       = new JLabel();
        lblSkipped     = new JLabel();
        resultCard     = buildResultCard();
        resultCard.setVisible(false);

        setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(buildContent(), BorderLayout.CENTER);
        wireActions();

        AuditSession session = window.getSession();
        session.addStateListener(this::updateButtons);
        // Al cambiar de catálogo (o de ACES) no debe quedar nada del ACES anterior en pantalla
        session.addAcesDiscardedListener(this::onAcesDiscarded);
        updateButtons();
    }

    // ── Layout ────────────────────────────────────────────────────────────

    private javax.swing.JComponent buildContent() {
        JPanel col = Ui.column(MainWindow.px(720));
        col.add(Ui.pageHeader("Archivo ACES",
                "Archivo Excel con las aplicaciones a auditar (hoja de aplicaciones)"));
        col.add(Box.createVerticalStrut(MainWindow.px(24)));
        JPanel selection = buildSelectionCard();
        selection.setAlignmentX(CENTER_ALIGNMENT);
        col.add(selection);
        col.add(Box.createVerticalStrut(MainWindow.px(20)));
        resultCard.setAlignmentX(CENTER_ALIGNMENT);
        col.add(resultCard);
        return Ui.page(col, Ui.BG);
    }

    private JPanel buildSelectionCard() {
        JPanel fileRow = new JPanel(new BorderLayout(MainWindow.px(10), 0));
        fileRow.setOpaque(false);
        fileRow.setAlignmentX(LEFT_ALIGNMENT);
        fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_H));
        pathField.setPreferredSize(new Dimension(MainWindow.px(340), ROW_H));
        btnBrowse.setPreferredSize(new Dimension(btnBrowse.getPreferredSize().width, ROW_H));
        fileRow.add(pathField, BorderLayout.CENTER);
        fileRow.add(btnBrowse, BorderLayout.EAST);

        JPanel loadRow = Ui.buttonRow(java.awt.FlowLayout.LEFT, btnLoad);
        loadRow.setBorder(BorderFactory.createEmptyBorder(MainWindow.px(24), 0, 0, 0));
        loadRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, loadRow.getPreferredSize().height));

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        JLabel title = Ui.cardTitle("Selección de archivo ACES");
        title.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(MainWindow.px(14)));
        body.add(Ui.hRule());
        body.add(Box.createVerticalStrut(MainWindow.px(20)));
        body.add(Ui.fieldLabel("Archivo ACES (.xlsx)"));
        body.add(Box.createVerticalStrut(MainWindow.px(8)));
        body.add(fileRow);
        body.add(Box.createVerticalStrut(MainWindow.px(6)));
        body.add(Ui.hint("Ej: ACES Keep on Green.xlsx"));
        body.add(sheetSection);
        body.add(loadRow);

        return Ui.card(MainWindow.SCI_BLUE, body).maxWidth(MainWindow.px(720)).fitHeight();
    }

    private JPanel buildSheetSection() {
        sheetCombo.setPreferredSize(new Dimension(MainWindow.px(340), ROW_H));
        sheetCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_H));
        sheetCombo.setAlignmentX(LEFT_ALIGNMENT);
        sheetStatus.setAlignmentX(LEFT_ALIGNMENT);

        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(MainWindow.px(20), 0, 0, 0));
        row.add(Ui.fieldLabel("Hoja a auditar"));
        row.add(Box.createVerticalStrut(MainWindow.px(8)));
        row.add(sheetCombo);
        row.add(Box.createVerticalStrut(MainWindow.px(6)));
        row.add(sheetStatus);
        return row;
    }

    private JPanel buildResultCard() {
        lblResultTitle.setFont(MainWindow.font(Font.BOLD, 14));

        JPanel head = new JPanel(new BorderLayout(0, MainWindow.px(14)));
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, MainWindow.px(16), 0));
        head.add(lblResultTitle, BorderLayout.NORTH);
        head.add(Ui.hRule(),     BorderLayout.SOUTH);

        JPanel statsGrid = new JPanel(new GridLayout(0, 2, MainWindow.px(16), MainWindow.px(12)));
        statsGrid.setOpaque(false);
        statsGrid.add(statLabel("Hoja auditada"));
        statsGrid.add(lblSheet);
        statsGrid.add(statLabel("Aplicaciones cargadas"));
        statsGrid.add(lblApps);
        statsGrid.add(statLabel("Filas omitidas (sin Make)"));
        statsGrid.add(lblSkipped);

        JButton btnCont = new Ui.Button("Ejecutar auditoría  →", Ui.Kind.PRIMARY);
        btnCont.setPreferredSize(new Dimension(MainWindow.px(220), MainWindow.px(40)));
        btnCont.addActionListener(e -> window.getBtnRun().doClick());

        JPanel contRow = Ui.buttonRow(java.awt.FlowLayout.LEFT, btnCont);
        contRow.setBorder(BorderFactory.createEmptyBorder(MainWindow.px(24), 0, 0, 0));

        JPanel inner = new JPanel(new BorderLayout(0, 0));
        inner.setOpaque(false);
        inner.add(head,      BorderLayout.NORTH);
        inner.add(statsGrid, BorderLayout.CENTER);
        inner.add(contRow,   BorderLayout.SOUTH);

        return Ui.card(MainWindow.FLUSH_ORANGE, inner).maxWidth(MainWindow.px(720)).fitHeight();
    }

    // ── Fábrica de componentes ────────────────────────────────────────────

    private static JTextField buildPathField() {
        JTextField f = new Ui.TextField();
        f.setEditable(false);
        f.setToolTipText("Ruta del archivo ACES seleccionado");
        return f;
    }

    private static JButton buildBrowseBtn() {
        return new Ui.Button("Examinar…", Ui.Kind.OUTLINE, MainWindow.SCI_BLUE);
    }

    private static JButton buildLoadBtn() {
        JButton btn = new Ui.Button("Cargar ACES", Ui.Kind.SECONDARY);
        btn.setPreferredSize(new Dimension(MainWindow.px(200), MainWindow.px(40)));
        btn.setEnabled(false);
        return btn;
    }

    private static JComboBox<String> buildSheetCombo() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(MainWindow.font(Font.PLAIN, 12));
        cb.setFocusable(false);
        return cb;
    }

    private static JLabel statLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(MainWindow.font(Font.PLAIN, 12));
        l.setForeground(MainWindow.MID_GRAY);
        return l;
    }

    // ── Lógica ────────────────────────────────────────────────────────────

    private void wireActions() {
        btnBrowse.addActionListener(e -> openFileChooser());
        btnLoad.addActionListener(e -> loadApplications());
        sheetCombo.addActionListener(e -> {
            selectedSheet = (String) sheetCombo.getSelectedItem();
            updateButtons();
        });
    }

    /**
     * Activa los botones del panel: sin catálogo o durante una operación larga no
     * se puede elegir ni cargar; "Cargar ACES" además necesita archivo y hoja.
     */
    private void updateButtons() {
        boolean can = window.getSession().canLoadAces();
        btnBrowse.setEnabled(can);
        btnLoad.setEnabled(can && selectedFile != null && sheetsReady
            && selectedSheet != null && !selectedSheet.isEmpty());
    }

    /**
     * La sesión descartó el ACES (otro catálogo, o el usuario eligió cargar otro
     * archivo): se quita la tarjeta del ACES anterior y el panel vuelve al estado
     * inicial, sin archivo ni selector de hoja. Si el descarte lo pidió el propio
     * panel para cargar la selección actual, la selección se conserva.
     */
    private void onAcesDiscarded() {
        loadedSheet = null;
        resultCard.setVisible(false);
        if (!discardingForReload) {
            selectedFile  = null;
            selectedSheet = null;
            sheetsReady   = false;
            pathField.setText("");
            sheetCombo.setModel(new DefaultComboBoxModel<>());
            sheetSection.setVisible(false);
        }
        updateButtons();
        revalidate();
        repaint();
    }

    /**
     * Con un ACES ya cargado, pregunta si se reemplaza por el elegido o se sigue
     * con el actual. Por defecto, y si se cierra el diálogo, se sigue con el actual.
     *
     * @param chosen      archivo elegido
     * @param chosenSheet hoja elegida, o {@code null} si todavía no se eligió
     * @return {@code true} si el usuario elige cargar el elegido
     */
    private boolean confirmReplaceAces(File chosen, String chosenSheet) {
        File current = window.getSession().getAcesFile();
        boolean sameFile = ExcelReportGenerator.isSameFile(chosen, current);
        String loadOption;
        StringBuilder msg = new StringBuilder();
        if (sameFile && chosenSheet != null && loadedSheet != null && !chosenSheet.equals(loadedSheet)) {
            loadOption = "Cargar la otra hoja";
            msg.append("Ya está cargada la hoja \"").append(loadedSheet).append("\" de este archivo:\n")
               .append(chosen.getAbsolutePath())
               .append("\n\n¿Desea cargar la hoja \"").append(chosenSheet)
               .append("\" o seguir trabajando con la actual?");
        } else if (sameFile) {
            loadOption = "Volver a cargarlo";
            msg.append("El archivo elegido es el ACES que ya está cargado:\n")
               .append(chosen.getAbsolutePath())
               .append("\n\n¿Desea volver a cargarlo o seguir trabajando con el actual?");
        } else {
            loadOption = "Cargar el archivo nuevo";
            msg.append("Ya hay un archivo ACES cargado:\n")
               .append(current != null ? current.getAbsolutePath() : "-")
               .append("\n\nArchivo elegido:\n").append(chosen.getAbsolutePath())
               .append("\n\n¿Desea cargar el archivo nuevo o seguir trabajando con el actual?");
        }
        msg.append("\n\nSi lo carga, se descartan las aplicaciones, los resultados y las estadísticas "
            + "del ACES actual. El historial de auditorías se conserva.");
        Object[] options = {loadOption, "Seguir con el actual"};
        int choice = JOptionPane.showOptionDialog(window, msg.toString(), "Cambiar de archivo ACES",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        return choice == 0;
    }

    private void openFileChooser() {
        JFileChooser chooser = new JFileChooser(
                lastDir != null ? lastDir : new File(System.getProperty("user.home")));
        chooser.setDialogTitle("Seleccionar archivo ACES");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo Excel (.xlsx)", "xlsx"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(window) != JFileChooser.APPROVE_OPTION) return;
        File chosen = chooser.getSelectedFile();
        lastDir = chosen.getParentFile();

        // Con un ACES cargado, el usuario decide si lo reemplaza o sigue trabajando con él
        AuditSession session = window.getSession();
        if (session.hasAces()) {
            if (!confirmReplaceAces(chosen, null)) return;   // seguir con el actual: nada cambia
            session.discardAces();                          // no queda nada del anterior
        }

        selectedFile = chosen;
        pathField.setText(selectedFile.getAbsolutePath());

        sheetsReady   = false;
        selectedSheet = null;
        resultCard.setVisible(false);
        sheetSection.setVisible(false);
        sheetStatus.setText("Leyendo hojas…");
        sheetStatus.setForeground(MainWindow.MID_GRAY);
        sheetCombo.setModel(new DefaultComboBoxModel<>());
        updateButtons();

        loadSheetNames(selectedFile);
    }

    private void loadSheetNames(File file) {
        sheetSection.setVisible(true);
        sheetStatus.setVisible(true);
        revalidate();

        new SwingWorker<List<String>, Void>() {
            @Override protected List<String> doInBackground() throws Exception {
                return ExcelApplicationParser.readSheetNames(file);
            }
            @Override protected void done() {
                try {
                    List<String> sheets = get();
                    
                    // Si solo hay una hoja, cargar directamente sin mostrar el combo
                    if (sheets.size() == 1) {
                        selectedSheet = sheets.get(0);
                        sheetSection.setVisible(false);
                        sheetStatus.setVisible(false);
                    } else {
                        // Múltiples hojas: mostrar combo para que el usuario elija
                        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
                        for (String s : sheets) model.addElement(s);
                        sheetCombo.setModel(model);

                        String def = ExcelApplicationParser.DEFAULT_SHEET_NAME;
                        int selectedIndex = 0;
                        for (int i = 0; i < model.getSize(); i++) {
                            if (def.equals(model.getElementAt(i))) {
                                selectedIndex = i;
                                break;
                            }
                        }
                        sheetCombo.setSelectedIndex(selectedIndex);
                        sheetStatus.setVisible(false);
                        selectedSheet = (String) sheetCombo.getSelectedItem();
                    }
                    sheetsReady = true;
                } catch (Exception ex) {
                    sheetStatus.setText("No se pudieron leer las hojas del archivo.");
                    sheetStatus.setForeground(MainWindow.C_ERROR);
                    sheetsReady = false;
                }
                updateButtons();
                revalidate(); repaint();
            }
        }.execute();
    }

    private void loadApplications() {
        final AuditSession session = window.getSession();
        final File   file  = selectedFile;
        final String sheet = selectedSheet;
        if (file == null || sheet == null) return;

        // El ACES se lee con las columnas del catálogo cargado: el catálogo va primero
        final Catalog catalog = session.getCatalog();
        if (catalog == null) {
            JOptionPane.showMessageDialog(window,
                "Cargue primero el catálogo de atributos: el archivo ACES se lee con las "
                    + "columnas que el catálogo conoce.",
                "Falta el catálogo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (session.isOperationInProgress()) return;
        // Con un ACES cargado (se vuelve a pulsar "Cargar ACES", o se eligió otra hoja),
        // el usuario decide si lo reemplaza; si sí, se descarta antes de leer el nuevo
        if (session.hasAces()) {
            if (!confirmReplaceAces(file, sheet)) return;
            discardingForReload = true;
            try {
                session.discardAces();
            } finally {
                discardingForReload = false;
            }
        }
        // Una sola operación larga a la vez (carga, auditoría o exportación)
        if (!session.tryBeginOperation()) return;
        window.setStatus("Cargando ACES…  Detectando hoja de aplicaciones.");

        // El parser se crea aquí para leer cuántas filas descartó al terminar la carga
        final ExcelApplicationParser parser = new ExcelApplicationParser();
        new SwingWorker<List<Application>, Void>() {
            @Override protected List<Application> doInBackground() throws Exception {
                // Solo se leen las columnas que coinciden con los atributos del catálogo
                // tomado en el hilo de Swing al empezar la carga
                return parser.parse(file, sheet, catalog.getAllAttributeNames());
            }
            @Override protected void done() {
                try {
                    List<Application> apps = get();
                    if (session.getCatalog() != catalog) {
                        // No debería pasar (el catálogo no cambia durante una operación),
                        // pero un ACES leído con las columnas de otro catálogo no se usa
                        window.setStatus("✘  El catálogo cambió durante la carga; vuelva a cargar el ACES.",
                            MainWindow.C_ERROR);
                        return;
                    }
                    session.setAces(apps, file);
                    loadedSheet = sheet;
                    showSuccess(apps, sheet);
                    showSkippedRows(parser.getSkippedRowCount());
                    window.setStatus(
                        "✔  ACES cargado — " + fmt(apps.size()) + " aplicaciones."
                            + (parser.getSkippedRowCount() > 0
                                ? "  ⚠ " + fmt(parser.getSkippedRowCount()) + " filas omitidas (sin Make)."
                                : ""),
                        MainWindow.C_OK);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    session.setAces(null, null);
                    resultCard.setVisible(false);
                    JOptionPane.showMessageDialog(window,
                        "No se pudo cargar el archivo ACES:\n\n"
                            + (cause != null ? cause.getMessage() : ex.getMessage()),
                        "Error de carga", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error al cargar el archivo ACES.", MainWindow.C_ERROR);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(window, "Error inesperado:\n\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error inesperado.", MainWindow.C_ERROR);
                } finally {
                    session.endOperation();
                }
            }
        }.execute();
    }

    private void showSuccess(List<Application> apps, String sheetName) {
        lblResultTitle.setText("✔  Archivo ACES cargado correctamente");
        lblResultTitle.setForeground(MainWindow.FLUSH_ORANGE);

        lblSheet.setText(sheetName);
        lblSheet.setFont(MainWindow.font(Font.BOLD, 12));
        lblSheet.setForeground(MainWindow.FLUSH_ORANGE);

        lblApps.setText(fmt(apps.size()));
        lblApps.setFont(MainWindow.font(Font.BOLD, 12));
        lblApps.setForeground(MainWindow.FLUSH_ORANGE);

        resultCard.setVisible(true);
        revalidate(); repaint();
    }

    /**
     * Informa de las filas que el parser descartó por no tener Make: esas
     * aplicaciones no se validan ni aparecen en el reporte, así que el usuario
     * debe poder verlo (antes solo se escribía en la consola).
     */
    private void showSkippedRows(int skipped) {
        lblSkipped.setFont(MainWindow.font(Font.BOLD, 12));
        if (skipped == 0) {
            lblSkipped.setText("Ninguna");
            lblSkipped.setForeground(MainWindow.FLUSH_ORANGE);
        } else {
            lblSkipped.setText(fmt(skipped) + " (no se auditan)");
            lblSkipped.setForeground(MainWindow.C_ERROR);
        }
    }

    private static String fmt(int n) {
        return NumberFormat.getNumberInstance(new Locale("es", "ES")).format(n);
    }
}