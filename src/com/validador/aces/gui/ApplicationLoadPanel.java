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
import com.validador.aces.parsers.ExcelApplicationParser;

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
            btnLoad.setEnabled(selectedSheet != null && !selectedSheet.isEmpty());
        });
    }

    private void openFileChooser() {
        JFileChooser chooser = new JFileChooser(
                lastDir != null ? lastDir : new File(System.getProperty("user.home")));
        chooser.setDialogTitle("Seleccionar archivo ACES");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo Excel (.xlsx)", "xlsx"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(window) != JFileChooser.APPROVE_OPTION) return;

        selectedFile = chooser.getSelectedFile();
        lastDir      = selectedFile.getParentFile();
        pathField.setText(selectedFile.getAbsolutePath());

        btnLoad.setEnabled(false);
        resultCard.setVisible(false);
        sheetSection.setVisible(false);
        sheetStatus.setText("Leyendo hojas…");
        sheetStatus.setForeground(MainWindow.MID_GRAY);
        sheetCombo.setModel(new DefaultComboBoxModel<>());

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
                        btnLoad.setEnabled(true);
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
                        btnLoad.setEnabled(selectedSheet != null);
                    }
                } catch (Exception ex) {
                    sheetStatus.setText("No se pudieron leer las hojas del archivo.");
                    sheetStatus.setForeground(MainWindow.C_ERROR);
                    btnLoad.setEnabled(false);
                }
                revalidate(); repaint();
            }
        }.execute();
    }

    private void loadApplications() {
        btnLoad.setEnabled(false);
        btnBrowse.setEnabled(false);
        window.setButtonsEnabled(false);
        window.setStatus("Cargando ACES…  Detectando hoja de aplicaciones.");

        final File   file  = selectedFile;
        final String sheet = selectedSheet;

        // El parser se crea aquí para leer cuántas filas descartó al terminar la carga
        final ExcelApplicationParser parser = new ExcelApplicationParser();
        new SwingWorker<List<Application>, Void>() {
            @Override protected List<Application> doInBackground() throws Exception {
                // Solo se leen las columnas que coinciden con los atributos del catálogo cargado
                com.validador.aces.models.Catalog catalog = window.getLoadedCatalog();
                java.util.Set<String> interest = catalog != null ? catalog.getAllAttributeNames() : null;
                return parser.parse(file, sheet, interest);
            }
            @Override protected void done() {
                try {
                    List<Application> apps = get();
                    window.setLoadedAcesFile(file);
                    window.setLoadedApplications(apps);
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
                    JOptionPane.showMessageDialog(window,
                        "No se pudo cargar el archivo ACES:\n\n"
                            + (cause != null ? cause.getMessage() : ex.getMessage()),
                        "Error de carga", JOptionPane.ERROR_MESSAGE);
                    window.setStatus("✘  Error al cargar el archivo ACES.", MainWindow.C_ERROR);
                    window.setLoadedApplications(null);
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