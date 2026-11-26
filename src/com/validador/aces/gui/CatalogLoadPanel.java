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
            btnLoad.setEnabled(selectedSheet != null && !selectedSheet.isEmpty());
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

        selectedFile = chooser.getSelectedFile();
        lastDir      = selectedFile.getParentFile();
        pathField.setText(selectedFile.getAbsolutePath());

        // Resetear estado anterior
        btnLoad.setEnabled(false);
        resultCard.setVisible(false);
        sheetSection.setVisible(false);
        sheetStatus.setText("Leyendo hojas…");
        sheetStatus.setForeground(MainWindow.MID_GRAY);
        sheetCombo.setModel(new DefaultComboBoxModel<>());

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
                    btnLoad.setEnabled(selectedSheet != null);
                } catch (Exception ex) {
                    sheetStatus.setText("No se pudieron leer las hojas del archivo.");
                    sheetStatus.setForeground(MainWindow.C_ERROR);
                    btnLoad.setEnabled(false);
                }
                revalidate();
                repaint();
            }
        }.execute();
    }

    /** Parsea el catálogo en background usando la hoja seleccionada. */
    private void loadCatalog() {
        btnLoad.setEnabled(false);
        btnBrowse.setEnabled(false);
        window.setButtonsEnabled(false);
        window.setStatus("Cargando catálogo…  Por favor espere.");

        final File   file  = selectedFile;
        final String sheet = selectedSheet;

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
                    window.setLoadedCatalog(catalog);
                    showSuccess(catalog, sheet);
                    showWarnings(parser.getWarnings());
                    window.setStatus(
                        "✔  Catálogo cargado — "
                            + fmt(catalog.getProductLineCount())
                            + " líneas de producto.",
                        MainWindow.C_OK);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    JOptionPane.showMessageDialog(window,
                        "No se pudo cargar el catálogo:\n\n"
                            + (cause != null ? cause.getMessage() : ex.getMessage()),
                        "Error de carga", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error al cargar el catálogo.", MainWindow.C_ERROR);
                    window.setLoadedCatalog(null);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(window, "Error inesperado:\n\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error inesperado.", MainWindow.C_ERROR);
                } finally {
                    btnLoad.setEnabled(true);
                    btnBrowse.setEnabled(true);
                    window.setButtonsEnabled(true);
                }
            }
        }.execute();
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
     * Muestra los avisos del parser en la tarjeta de resultado y, si los hay, el
     * detalle en un diálogo: un requisito desconocido o una columna sin encabezado
     * cambian el cálculo de cumplimiento y no deben pasar desapercibidos.
     */
    private void showWarnings(List<String> warnings) {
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