package com.validador.aces.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.validador.aces.models.AuditReport;

/**
 * Panel que muestra el historial de auditorías realizadas en la sesión.
 *
 * <p>Cada vez que {@link ValidationPanel} completa una auditoría llama a
 * {@link MainWindow#addAuditReport(AuditReport)}, y este panel muestra
 * todos los reportes acumulados en la sesión. La tabla incluye timestamp,
 * acción, detalles, resultado y duración.</p>
 *
 * <p>El botón "Exportar historial" guarda la tabla como CSV en el archivo
 * elegido por el usuario.</p>
 */
public class AuditPanel extends JPanel {

    public static final String CARD_NAME = "AUDIT_HISTORY";

    private static final DateTimeFormatter TS_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MainWindow window;
    private final DefaultTableModel tableModel;
    private final JTable table;

    // ── Constructor ───────────────────────────────────────────────────────

    public AuditPanel(MainWindow window) {
        this.window = window;
        window.registerPanel(CARD_NAME, this);

        tableModel = new DefaultTableModel(
            new String[]{"Fecha / Hora", "Acción", "Detalles", "Resultado", "Duración (ms)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable();

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(
            0, MainWindow.px(28) - Ui.Card.shadow(), MainWindow.px(18), MainWindow.px(28) - Ui.Card.shadow()));
        body.add(Ui.tableCard(table, null), BorderLayout.CENTER);

        setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(buildNorthBar(), BorderLayout.NORTH);
        add(body,            BorderLayout.CENTER);
        add(buildSouth(),    BorderLayout.SOUTH);
    }

    // ── API pública ───────────────────────────────────────────────────────

    /**
     * Agrega un reporte al historial y lo muestra en la tabla.
     * Hilo seguro: puede llamarse desde cualquier hilo (usa invokeLater internamente).
     *
     * @param report reporte a agregar; se ignora si es null
     */
    public void addReport(AuditReport report) {
        if (report == null) return;
        javax.swing.SwingUtilities.invokeLater(() -> {
            String ts = report.getTimestamp() != null
                ? report.getTimestamp().format(TS_FMT) : "—";
            tableModel.addRow(new Object[]{
                ts,
                report.getAction() != null ? report.getAction().toString() : "—",
                report.getDetails() != null ? report.getDetails() : "—",
                report.getResult()  != null ? report.getResult()  : "—",
                report.getDurationMillis()
            });
            // Scroll al final
            int last = tableModel.getRowCount() - 1;
            if (last >= 0) table.scrollRectToVisible(table.getCellRect(last, 0, true));
        });
    }

    // ── Layout ────────────────────────────────────────────────────────────

    private JPanel buildNorthBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(
            MainWindow.px(24), MainWindow.px(28), MainWindow.px(16), MainWindow.px(28)));
        bar.add(Ui.pageHeader("Historial de auditorías",
            "Auditorías ejecutadas en esta sesión"), BorderLayout.WEST);
        return bar;
    }

    private JPanel buildSouth() {
        JButton btnExport = new Ui.Button("Exportar historial", Ui.Kind.PRIMARY);
        JButton btnClear  = new Ui.Button("Limpiar historial",  Ui.Kind.OUTLINE, MainWindow.C_ERROR);
        JButton btnBack   = new Ui.Button("←  Volver",          Ui.Kind.OUTLINE, MainWindow.SCI_BLUE);

        btnExport.setPreferredSize(new Dimension(MainWindow.px(190), MainWindow.px(40)));

        btnExport.addActionListener(e -> exportHistory());
        btnClear.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(window,
                    "¿Limpiar todo el historial de auditorías?",
                    "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                tableModel.setRowCount(0);
                window.clearAuditHistory();
            }
        });
        btnBack.addActionListener(e -> window.showCard(MainWindow.CARD_WELCOME));

        return ValidationPanel.actionBar(btnBack, btnClear, btnExport);
    }

    // ── Tabla ─────────────────────────────────────────────────────────────

    private JTable buildTable() {
        JTable t = new JTable(tableModel);
        Ui.styleTable(t);
        t.getColumnModel().getColumn(0).setPreferredWidth(MainWindow.px(170));
        t.getColumnModel().getColumn(1).setPreferredWidth(MainWindow.px(120));
        t.getColumnModel().getColumn(2).setPreferredWidth(MainWindow.px(300));
        t.getColumnModel().getColumn(3).setPreferredWidth(MainWindow.px(300));
        t.getColumnModel().getColumn(4).setPreferredWidth(MainWindow.px(130));
        Ui.CellRenderer right = new Ui.CellRenderer();
        right.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        t.getColumnModel().getColumn(4).setCellRenderer(right);
        return t;
    }

    // ── Exportación CSV ───────────────────────────────────────────────────

    private void exportHistory() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(window,
                "No hay registros en el historial para exportar.",
                "Historial vacío", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        File out = FileDialogHelper.chooseExcelSave(window,
            "Guardar historial de auditorías",
            new File(ConfigDialog.getDefaultExportDir(), "historial_auditoria.xlsx"));
        // Guardar como CSV (extensión .xlsx no es estrictamente correcta pero el usuario lo pide)
        if (out == null) return;
        // Usar .csv como archivo de texto plano
        File csv = new File(out.getAbsolutePath().replaceAll("\\.xlsx$", ".csv"));
        try (FileWriter fw = new FileWriter(csv)) {
            // Header
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < tableModel.getColumnCount(); c++) {
                if (c > 0) sb.append(";");
                sb.append(tableModel.getColumnName(c));
            }
            fw.write(sb.toString() + "\n");
            // Rows
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                sb = new StringBuilder();
                for (int c = 0; c < tableModel.getColumnCount(); c++) {
                    if (c > 0) sb.append(";");
                    Object v = tableModel.getValueAt(r, c);
                    sb.append(v != null ? v.toString().replace(";", ",") : "");
                }
                fw.write(sb.toString() + "\n");
            }
            JOptionPane.showMessageDialog(window,
                "Historial exportado:\n" + csv.getAbsolutePath(),
                "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(window,
                "No se pudo exportar el historial:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}