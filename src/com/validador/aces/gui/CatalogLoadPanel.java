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
import java.io.FileNotFoundException;
import java.io.IOException;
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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.validador.aces.models.Catalog;
import com.validador.aces.parsers.ExcelCatalogParser;

/**
 * Panel de carga del catálogo de atributos ACES.
 *
 * <h2>Flujo de uso</h2>
 * <ol>
 *   <li>El usuario hace clic en "Examinar…": se abre un {@link JFileChooser}
 *       filtrado por .xlsx.</li>
 *   <li>Al seleccionar el archivo, se leen los nombres de hojas en segundo plano
 *       y aparece un {@link JComboBox} para que el usuario elija cuál auditar.</li>
 *   <li>El botón "Cargar catálogo" se habilita únicamente cuando hay un archivo
 *       y una hoja seleccionados.</li>
 *   <li>La carga real se ejecuta en {@link SwingWorker} para no bloquear el EDT.
 *       Tras el éxito se muestra una card de resultados con las métricas del
 *       catálogo.</li>
 * </ol>
 */
public class CatalogLoadPanel extends JPanel {

    private static File lastDir = null;   // recuerda el último directorio

    private final MainWindow window;
    private File   selectedFile  = null;
    private String selectedSheet = null;
    /** Ya se leyeron los nombres de hoja del archivo elegido. */
    private boolean sheetsReady  = false;

    // ── Componentes mutables ──────────────────────────────────────────────
    private final JTextField         pathField;
    private final JButton            btnBrowse;
    private final JButton            btnLoad;
    private final JComboBox<String>  sheetCombo;
    private final JPanel             sheetSection;   // fila hoja (oculta al inicio)
    private final JLabel             sheetStatus;    // "Leyendo hojas…"

    // Card de resultado
    private final JPanel  resultCard;
    private final JLabel  lblResultTitle;
    private final JLabel  lblLines;
    private final JLabel  lblAttrs;
    private final JLabel  lblSheet;
    private final JLabel  lblWarnings;

    // Altura uniforme para todos los controles de entrada
    private static final int ROW_H = MainWindow.px(38);

    // ── Constructor ───────────────────────────────────────────────────────

    public CatalogLoadPanel(MainWindow window) {
        this.window = window;
        window.registerPanel(MainWindow.CARD_CATALOG, this);
        window.getBtnCatalog().addActionListener(e ->
                window.showCard(MainWindow.CARD_CATALOG));

        // Inicializar componentes antes del layout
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
        lblLines       = new JLabel();
        lblAttrs       = new JLabel();
        lblSheet       = new JLabel();
        lblWarnings    = new JLabel();
        resultCard     = buildResultCard();
        resultCard.setVisible(false);

        setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(buildContent(), BorderLayout.CENTER);

        wireActions();
        window.getSession().addStateListener(this::updateButtons);
        updateButtons();
    }

    // ── Layout ────────────────────────────────────────────────────────────

    private javax.swing.JComponent buildContent() {
        JPanel col = Ui.column(MainWindow.px(720));
        col.add(Ui.pageHeader("Catálogo de atributos",
                "Archivo Excel con la definición de atributos por línea de producto"));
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
        // ── Fila de archivo (campo + botón misma altura) ───────────────
        JPanel fileRow = new JPanel(new BorderLayout(MainWindow.px(10), 0));
        fileRow.setOpaque(false);
        fileRow.setAlignmentX(LEFT_ALIGNMENT);
        fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_H));
        pathField.setPreferredSize(new Dimension(MainWindow.px(340), ROW_H));
        btnBrowse.setPreferredSize(new Dimension(btnBrowse.getPreferredSize().width, ROW_H));
        fileRow.add(pathField, BorderLayout.CENTER);
        fileRow.add(btnBrowse, BorderLayout.EAST);

        // ── Botón cargar ───────────────────────────────────────────────
        JPanel loadRow = Ui.buttonRow(java.awt.FlowLayout.LEFT, btnLoad);
        loadRow.setBorder(BorderFactory.createEmptyBorder(MainWindow.px(24), 0, 0, 0));
        loadRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, loadRow.getPreferredSize().height));

        // ── Composición del cuerpo ─────────────────────────────────────
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        JLabel title = Ui.cardTitle("Selección de archivo");
        title.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(MainWindow.px(14)));
        body.add(Ui.hRule());
        body.add(Box.createVerticalStrut(MainWindow.px(20)));
        body.add(Ui.fieldLabel("Archivo de catálogo (.xlsx)"));
        body.add(Box.createVerticalStrut(MainWindow.px(8)));
        body.add(fileRow);
        body.add(Box.createVerticalStrut(MainWindow.px(6)));
        body.add(Ui.hint("Ej: Atributos ACES por línea de producto.xlsx"));
        body.add(sheetSection);   // ← aparece dinámicamente
        body.add(loadRow);

        return Ui.card(MainWindow.FLUSH_ORANGE, body).maxWidth(MainWindow.px(720)).fitHeight();
    }

    /** Fila dinámica con selector de hoja. */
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
        statsGrid.add(statLabel("Líneas de producto"));
        statsGrid.add(lblLines);
        statsGrid.add(statLabel("Atributos por línea (aprox.)"));
        statsGrid.add(lblAttrs);
        statsGrid.add(statLabel("Avisos de lectura"));
        statsGrid.add(lblWarnings);

        JButton btnCont = new Ui.Button("Continuar: Cargar ACES  →", Ui.Kind.SECONDARY);
        btnCont.addActionListener(e -> window.showCard(MainWindow.CARD_ACES));

        JPanel contRow = Ui.buttonRow(java.awt.FlowLayout.LEFT, btnCont);
        contRow.setBorder(BorderFactory.createEmptyBorder(MainWindow.px(24), 0, 0, 0));

        JPanel inner = new JPanel(new BorderLayout(0, 0));
        inner.setOpaque(false);
        inner.add(head,      BorderLayout.NORTH);
        inner.add(statsGrid, BorderLayout.CENTER);
        inner.add(contRow,   BorderLayout.SOUTH);

        return Ui.card(MainWindow.SCI_BLUE, inner).maxWidth(MainWindow.px(720)).fitHeight();
    }

    // ── Fábrica de componentes ────────────────────────────────────────────

    private static JTextField buildPathField() {
        JTextField f = new Ui.TextField();
        f.setEditable(false);
        f.setToolTipText("Ruta del catálogo seleccionado");
        return f;
    }

    private static JButton buildBrowseBtn() {
        return new Ui.Button("Examinar…", Ui.Kind.OUTLINE, MainWindow.SCI_BLUE);
    }

    private static JButton buildLoadBtn() {
        JButton btn = new Ui.Button("Cargar catálogo", Ui.Kind.PRIMARY);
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
        btnLoad.addActionListener(e -> loadCatalog());
        sheetCombo.addActionListener(e -> {
            selectedSheet = (String) sheetCombo.getSelectedItem();
            updateButtons();
        });
    }

    /** Abre el selector de archivos; si se elige uno, carga sus hojas. */
    private void openFileChooser() {
        JFileChooser chooser = new JFileChooser(
                lastDir != null ? lastDir : new File(System.getProperty("user.home")));
        chooser.setDialogTitle("Seleccionar catálogo de atributos ACES");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo Excel (.xlsx)", "xlsx"));
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(window) != JFileChooser.APPROVE_OPTION) return;
        File chosen = chooser.getSelectedFile();
        lastDir = chosen.getParentFile();

        // Con un ACES cargado, cambiar de catálogo lo descarta: el usuario decide
        if (!confirmDiscardAces()) return;

        selectedFile = chosen;
        pathField.setText(selectedFile.getAbsolutePath());

        // Resetear estado anterior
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

    /** Lee los nombres de hojas en background y puebla el JComboBox. */
    private void loadSheetNames(File file) {
        sheetSection.setVisible(true);
        sheetStatus.setVisible(true);
        revalidate();

        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return ExcelCatalogParser.readSheetNames(file);
            }

            @Override
            protected void done() {
                try {
                    List<String> sheets = get();
                    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
                    for (String s : sheets) model.addElement(s);
                    sheetCombo.setModel(model);

                    // Auto-seleccionar la hoja predeterminada si existe
                    String def = ExcelCatalogParser.DEFAULT_SHEET_NAME;
                    for (int i = 0; i < model.getSize(); i++) {
                        if (def.equals(model.getElementAt(i))) {
                            sheetCombo.setSelectedIndex(i);
                            break;
                        }
                    }

                    sheetStatus.setVisible(false);
                    selectedSheet = (String) sheetCombo.getSelectedItem();
                    sheetsReady = true;
                } catch (Exception ex) {
                    sheetStatus.setText("No se pudieron leer las hojas del archivo.");
                    sheetStatus.setForeground(MainWindow.C_ERROR);
                    sheetsReady = false;
                }
                updateButtons();
                revalidate();
                repaint();
            }
        }.execute();
    }

    /** Parsea el catálogo en background usando la hoja seleccionada. */
    private void loadCatalog() {
        final AuditSession session = window.getSession();
        final File   file  = selectedFile;
        final String sheet = selectedSheet;
        if (file == null || sheet == null) return;
        if (session.isOperationInProgress()) return;
        // Volver a pulsar "Cargar catálogo" con un ACES cargado también lo descartaría
        if (!confirmDiscardAces()) return;
        // Una sola operación larga a la vez (carga, auditoría o exportación)
        if (!session.tryBeginOperation()) return;
        window.setStatus("Cargando catálogo…  Por favor espere.");

        // El parser se crea aquí para leer sus avisos al terminar la carga
        final ExcelCatalogParser parser = new ExcelCatalogParser();
        new SwingWorker<Catalog, Void>() {
            @Override
            protected Catalog doInBackground() throws Exception {
                return parser.parse(file, sheet);
            }

            @Override
            protected void done() {
                try {
                    Catalog catalog = get();
                    // Otro catálogo descarta el ACES cargado (se leyó con otras columnas)
                    session.setCatalog(catalog, file, sheet);
                    showSuccess(catalog, sheet);
                    // La próxima vez que se abra la aplicación, este catálogo se carga solo
                    boolean remembered = rememberCatalog(file, sheet);
                    showWarnings(parser.getWarnings(), true);
                    window.setStatus(
                        "✔  Catálogo cargado — "
                            + fmt(catalog.getProductLineCount())
                            + " líneas de producto."
                            + (remembered ? "" : "  ⚠ No se pudo guardar su ruta para la próxima vez."),
                        MainWindow.C_OK);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    session.setCatalog(null, null, null);
                    resultCard.setVisible(false);
                    JOptionPane.showMessageDialog(window,
                        "No se pudo cargar el catálogo:\n\n"
                            + (cause != null ? cause.getMessage() : ex.getMessage()),
                        "Error de carga", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error al cargar el catálogo.", MainWindow.C_ERROR);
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

    /**
     * Carga en segundo plano el catálogo guardado en la configuración (el último que
     * se cargó correctamente). Se llama al abrir la aplicación. Si no hay ninguno
     * guardado, no hace nada.
     * <ul>
     *   <li>Si se lee bien, queda cargado, su tarjeta se llena (los avisos de lectura
     *       se muestran en la tarjeta y en la barra de estado, sin ventana emergente)
     *       y se abre la pantalla del ACES.</li>
     *   <li>Si el archivo ya no está en su ruta, avisa y abre la pantalla del catálogo
     *       para cargarlo a mano.</li>
     *   <li>Si no se puede leer, muestra la causa y abre la pantalla del catálogo con
     *       la ruta puesta y sus hojas, para reintentar.</li>
     * </ul>
     * La ruta guardada nunca se borra aquí (puede ser una unidad de red desconectada
     * un momento): solo la reemplaza otra carga correcta.
     */
    public void loadSavedCatalog() {
        AppConfig config = AppConfig.forCurrentUser();
        final File file = config.getCatalogFile();
        if (file == null) return;
        String savedSheet = config.getCatalogSheet();
        final String sheet = savedSheet != null ? savedSheet : ExcelCatalogParser.DEFAULT_SHEET_NAME;
        final AuditSession session = window.getSession();
        if (session.hasCatalog() || !session.tryBeginOperation()) return;
        window.setStatus("Cargando el catálogo guardado…  " + file.getName());

        final ExcelCatalogParser parser = new ExcelCatalogParser();
        new SwingWorker<Catalog, Void>() {
            @Override
            protected Catalog doInBackground() throws Exception {
                // En una unidad de red, comprobar el archivo puede tardar: nunca en el hilo de Swing
                if (!file.isFile()) throw new FileNotFoundException(file.getPath());
                return parser.parse(file, sheet);
            }

            @Override
            protected void done() {
                try {
                    Catalog catalog = get();
                    session.setCatalog(catalog, file, sheet);
                    selectedFile  = file;
                    selectedSheet = sheet;
                    sheetsReady   = false;
                    lastDir       = file.getParentFile();
                    pathField.setText(file.getAbsolutePath());
                    showSuccess(catalog, sheet);
                    List<String> warnings = parser.getWarnings();
                    showWarnings(warnings, false);
                    window.setStatus(
                        "✔  Catálogo cargado automáticamente: "
                            + fmt(catalog.getProductLineCount()) + " líneas de producto."
                            + (warnings.isEmpty() ? ""
                                : "  ⚠ " + warnings.size() + " avisos de lectura (ver la pantalla del catálogo)."),
                        MainWindow.C_OK);
                    window.showCard(MainWindow.CARD_ACES);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    window.showCard(MainWindow.CARD_CATALOG);
                    if (cause instanceof FileNotFoundException) {
                        window.setStatus("⚠  No se encontró el catálogo guardado; cárguelo de nuevo.",
                            MainWindow.C_ERROR);
                        JOptionPane.showMessageDialog(window,
                            "No se encontró el catálogo guardado en:\n" + file.getAbsolutePath()
                                + "\n\nCárguelo de nuevo; la nueva ruta quedará guardada.",
                            "Catálogo no encontrado", JOptionPane.WARNING_MESSAGE);
                    } else {
                        // Ruta puesta y hojas a la vista para reintentar con otra hoja
                        selectedFile = file;
                        lastDir      = file.getParentFile();
                        pathField.setText(file.getAbsolutePath());
                        loadSheetNames(file);
                        window.setStatus("✘  No se pudo cargar el catálogo guardado.", MainWindow.C_ERROR);
                        JOptionPane.showMessageDialog(window,
                            "No se pudo cargar el catálogo guardado:\n" + file.getAbsolutePath()
                                + "\n\n" + (cause != null ? cause.getMessage() : ex.getMessage())
                                + "\n\nElija la hoja y vuelva a cargarlo, o cargue otro catálogo.",
                            "Error de carga", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    window.setStatus("✘  Error inesperado al cargar el catálogo guardado.", MainWindow.C_ERROR);
                } finally {
                    session.endOperation();
                }
            }
        }.execute();
    }

    /**
     * Guarda la ruta y la hoja del catálogo para cargarlo solo al abrir la aplicación.
     *
     * @return {@code false} si no se pudo escribir la configuración
     */
    private static boolean rememberCatalog(File file, String sheet) {
        try {
            AppConfig.forCurrentUser().saveCatalog(file, sheet);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    /**
     * Si hay un ACES cargado, pregunta si se cambia de catálogo: el ACES se lee con
     * las columnas del catálogo, así que el cambio lo descarta junto con sus
     * resultados. Si se confirma, lo descarta en ese momento. Por defecto, y si se
     * cierra el diálogo, se sigue con el actual. Sin ACES cargado no pregunta.
     *
     * @return {@code true} si se puede seguir con el cambio de catálogo
     */
    private boolean confirmDiscardAces() {
        AuditSession session = window.getSession();
        if (!session.hasAces()) return true;
        File aces = session.getAcesFile();
        Object[] options = {"Cambiar de catálogo", "Seguir con el actual"};
        int choice = JOptionPane.showOptionDialog(window,
            "Hay un archivo ACES cargado:\n" + (aces != null ? aces.getAbsolutePath() : "-")
                + "\n\nEl ACES se lee con las columnas del catálogo, así que al cambiar de catálogo "
                + "se descartan el ACES, sus resultados y sus estadísticas, y habrá que volver a "
                + "cargarlo. El historial de auditorías se conserva.",
            "Cambiar de catálogo", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
            null, options, options[1]);
        if (choice != 0) return false;
        session.discardAces();
        return true;
    }

    /**
     * Activa los botones del panel: nada durante una operación larga (carga,
     * auditoría o exportación); "Cargar catálogo" además necesita archivo y hoja.
     */
    private void updateButtons() {
        boolean idle = !window.getSession().isOperationInProgress();
        btnBrowse.setEnabled(idle);
        btnLoad.setEnabled(idle && selectedFile != null && sheetsReady
            && selectedSheet != null && !selectedSheet.isEmpty());
    }

    private void showSuccess(Catalog catalog, String sheetName) {
        int totalAttrs = 0;
        for (com.validador.aces.models.ProductLine pl : catalog.getProductLines()) {
            totalAttrs += pl.getAttributeCount();
        }
        int attrPerLine = catalog.getProductLineCount() > 0
                ? totalAttrs / catalog.getProductLineCount() : 0;

        lblResultTitle.setText("✔  Catálogo cargado correctamente");
        lblResultTitle.setForeground(MainWindow.SCI_BLUE);

        lblSheet.setText(sheetName);
        lblSheet.setFont(MainWindow.font(Font.BOLD, 12));
        lblSheet.setForeground(MainWindow.SCI_BLUE);

        lblLines.setText(fmt(catalog.getProductLineCount()));
        lblLines.setFont(MainWindow.font(Font.BOLD, 12));
        lblLines.setForeground(MainWindow.SCI_BLUE);

        lblAttrs.setText(String.valueOf(attrPerLine));
        lblAttrs.setFont(MainWindow.font(Font.BOLD, 12));
        lblAttrs.setForeground(MainWindow.SCI_BLUE);

        resultCard.setVisible(true);
        revalidate();
        repaint();
    }

    /**
     * Muestra los avisos del parser en la tarjeta de resultado y, si los hay y
     * {@code popup} es true, el detalle en un diálogo: un requisito desconocido o
     * una columna sin encabezado cambian el cálculo de cumplimiento y no deben
     * pasar desapercibidos. En la carga automática al abrir no hay diálogo (el
     * detalle queda en el texto emergente de la tarjeta).
     */
    private void showWarnings(List<String> warnings, boolean popup) {
        lblWarnings.setFont(MainWindow.font(Font.BOLD, 12));
        if (warnings.isEmpty()) {
            lblWarnings.setText("Ninguno");
            lblWarnings.setForeground(MainWindow.SCI_BLUE);
            lblWarnings.setToolTipText(null);
            return;
        }

        String detail = String.join("\n", warnings);
        lblWarnings.setText(warnings.size() + " (ver detalle)");
        lblWarnings.setForeground(MainWindow.C_ERROR);
        lblWarnings.setToolTipText("<html>"
            + detail.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>")
            + "</html>");
        if (!popup) return;

        JTextArea area = new JTextArea(detail, 12, 60);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(window, new JScrollPane(area),
            "Avisos al leer el catálogo (" + warnings.size() + ")",
            JOptionPane.WARNING_MESSAGE);
    }

    private static String fmt(int n) {
        return NumberFormat.getNumberInstance(new Locale("es", "ES")).format(n);
    }
}