package com.validador.aces.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Kit visual compartido por todos los paneles de la GUI.
 *
 * <p>Usa solo la paleta de {@link MainWindow} más tintes neutros (grises muy
 * claros) para fondos, bordes y filas alternas. Los botones y tarjetas se pintan
 * a mano para que se vean igual con cualquier Look &amp; Feel: Nimbus ignora el
 * color de fondo de {@code JButton}, por lo que los botones del toolbar oscuro
 * quedaban grises y se perdían en el fondo.</p>
 */
public final class Ui {

    private Ui() { }

    // ── Neutros (tintes de gris, no colores de marca nuevos) ──────────────
    /** Fondo de las páginas: deja que las tarjetas blancas resalten. */
    static final Color BG          = new Color(0xF4F4F4);
    static final Color CARD_BORDER = new Color(0xE0E0E0);
    static final Color RULE        = new Color(0xEEEEEE);
    static final Color FIELD_BG    = new Color(0xFAFAFA);
    static final Color ROW_ALT     = new Color(0xFAFAFA);
    static final Color HEADER_BG   = new Color(0xF7F7F7);
    static final Color SELECTION   = new Color(0xEAF3FB);
    static final Color DARK_HOVER  = new Color(0x3D3D3D);
    static final Color DARK_LINE   = new Color(0x5A5A5A);
    static final Color DARK_TEXT   = new Color(0xE6E6E6);
    static final Color DARK_MUTED  = new Color(0x9A9A9A);

    static int radius() { return MainWindow.px(8); }

    // ── Look & Feel ───────────────────────────────────────────────────────

    /**
     * Instala Nimbus con los colores base ajustados a la paleta (barras de
     * desplazamiento y combos en gris neutro, barra de progreso naranja). Si
     * Nimbus no está disponible se mantiene el Look &amp; Feel por defecto.
     */
    public static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.put("control",                   BG);
                    UIManager.put("nimbusBase",                MainWindow.MID_GRAY);
                    UIManager.put("nimbusBlueGrey",            MainWindow.SILVER);
                    UIManager.put("nimbusFocus",               MainWindow.MALIBU);
                    UIManager.put("nimbusOrange",              MainWindow.FLUSH_ORANGE);
                    UIManager.put("nimbusSelectionBackground", MainWindow.SCI_BLUE);
                    UIManager.put("nimbusLightBackground",     MainWindow.WHITE);
                    UIManager.put("text",                      MainWindow.MINE_SHAFT);
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Sin Nimbus la aplicación funciona igual con el Look & Feel por defecto
        }
    }

    // ── Pintado ───────────────────────────────────────────────────────────

    /** Copia del Graphics con antialiasing de formas y texto como el del sistema. */
    static Graphics2D prepare(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Object hints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (hints instanceof Map) {
            g2.addRenderingHints((Map<?, ?>) hints);
        } else {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        return g2;
    }

    /** Mezcla {@code a} sobre {@code b}: ratio 0 = b, 1 = a. */
    static Color mix(Color a, Color b, double ratio) {
        double r = Math.max(0, Math.min(1, ratio));
        return new Color(
            (int) Math.round(a.getRed()   * r + b.getRed()   * (1 - r)),
            (int) Math.round(a.getGreen() * r + b.getGreen() * (1 - r)),
            (int) Math.round(a.getBlue()  * r + b.getBlue()  * (1 - r)));
    }

    // ── Botones ───────────────────────────────────────────────────────────

    /** Variantes de botón. */
    public enum Kind {
        /** Relleno naranja: la acción principal de cada pantalla. */
        PRIMARY,
        /** Relleno azul: acciones de carga y continuar. */
        SECONDARY,
        /** Fondo blanco con borde y texto del color de acento. */
        OUTLINE,
        /** Para el toolbar oscuro: borde gris claro y texto claro, siempre legible. */
        DARK
    }

    /**
     * Botón con fondo redondeado pintado a mano (independiente del Look &amp; Feel),
     * estados hover/pulsado/deshabilitado visibles y anillo de foco para teclado.
     */
    public static class Button extends JButton {
        private final Kind  kind;
        private final Color accent;
        private boolean onDark;

        public Button(String text, Kind kind) {
            this(text, kind, MainWindow.SCI_BLUE);
        }

        public Button(String text, Kind kind, Color accent) {
            super(text);
            this.kind   = kind;
            this.accent = accent;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(MainWindow.font(Font.BOLD, 12));
            setBorder(new EmptyBorder(MainWindow.px(8), MainWindow.px(18),
                                      MainWindow.px(8), MainWindow.px(18)));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        /** Marca el botón como situado sobre fondo oscuro (cambia el aspecto deshabilitado). */
        public Button onDark() {
            this.onDark = true;
            return this;
        }

        /** Mantiene la UI básica aunque cambie el Look &amp; Feel: el pintado es propio. */
        @Override public void updateUI() {
            setUI(new BasicButtonUI());
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width, MainWindow.px(96)),
                                 Math.max(d.height, MainWindow.px(36)));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = prepare(g);
            int w = getWidth(), h = getHeight(), r = radius();
            ButtonModel m = getModel();
            boolean en    = isEnabled();
            boolean hover = en && m.isRollover();
            boolean press = en && m.isArmed() && m.isPressed();

            Color disabledFill = onDark ? new Color(0x474747) : new Color(0xE6E6E6);
            Color fill = null, line = null, fg;
            switch (kind) {
                case PRIMARY:
                    fill = !en ? disabledFill
                         : (hover || press) ? MainWindow.CHELSEA_GEM : MainWindow.FLUSH_ORANGE;
                    fg = en ? MainWindow.WHITE : DARK_MUTED;
                    break;
                case SECONDARY:
                    fill = !en ? disabledFill
                         : press ? MainWindow.SCI_BLUE.darker()
                         : hover ? MainWindow.MALIBU : MainWindow.SCI_BLUE;
                    fg = en ? MainWindow.WHITE : DARK_MUTED;
                    break;
                case DARK:
                    fill = !en ? null : press ? DARK_LINE : hover ? DARK_HOVER : null;
                    line = !en ? new Color(0x474747) : hover ? MainWindow.SILVER : DARK_LINE;
                    fg   = !en ? new Color(0x8A8A8A) : hover ? MainWindow.WHITE : DARK_TEXT;
                    break;
                default: // OUTLINE
                    fill = !en ? MainWindow.WHITE
                         : press ? mix(accent, MainWindow.WHITE, 0.18)
                         : hover ? mix(accent, MainWindow.WHITE, 0.08) : MainWindow.WHITE;
                    line = en ? accent : MainWindow.SILVER;
                    fg   = en ? accent : MainWindow.SILVER;
                    break;
            }

            Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, r, r);
            if (fill != null) { g2.setColor(fill); g2.fill(shape); }
            if (line != null) {
                g2.setColor(line);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            if (en && isFocusOwner()) {
                g2.setColor(new Color(MainWindow.MALIBU.getRed(), MainWindow.MALIBU.getGreen(),
                                      MainWindow.MALIBU.getBlue(), 210));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, r, r));
            }

            g2.setFont(getFont());
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            Insets in = getInsets();
            String text = ellipsize(getText(), fm, w - in.left - in.right);
            int x = (w - fm.stringWidth(text)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, x, y);
            g2.dispose();
        }
    }

    private static String ellipsize(String text, FontMetrics fm, int width) {
        if (text == null) return "";
        if (fm.stringWidth(text) <= width) return text;
        String dots = "…";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + dots) > width) end--;
        return text.substring(0, end) + dots;
    }

    /** Botones de icono de la barra de título (cerrar, configuración). */
    static final class IconButton extends JButton {
        enum Glyph { CLOSE, GEAR }

        private final Glyph glyph;
        private final Color hoverBg;
        private final Color hoverFg;

        IconButton(Glyph glyph, Color hoverBg, Color hoverFg, String tooltip) {
            this.glyph   = glyph;
            this.hoverBg = hoverBg;
            this.hoverFg = hoverFg;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setToolTipText(tooltip);
            getAccessibleContext().setAccessibleName(tooltip);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(MainWindow.px(46), MainWindow.px(36)));
        }

        @Override public void updateUI() {
            setUI(new BasicButtonUI());
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = prepare(g);
            boolean hover = getModel().isRollover() || isFocusOwner();
            Color bg = hover ? hoverBg : MainWindow.MINE_SHAFT;
            g2.setColor(bg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(hover ? hoverFg : new Color(0xB0B0B0));

            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            if (glyph == Glyph.CLOSE) {
                float d = MainWindow.px(5);
                g2.setStroke(new BasicStroke(MainWindow.px(1) * 1.5f,
                                             BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new java.awt.geom.Line2D.Float(cx - d, cy - d, cx + d, cy + d));
                g2.draw(new java.awt.geom.Line2D.Float(cx - d, cy + d, cx + d, cy - d));
            } else {
                float outer = MainWindow.px(8), tooth = MainWindow.px(3);
                g2.translate(cx, cy);
                for (int i = 0; i < 8; i++) {
                    g2.fill(new Rectangle2D.Float(-tooth / 2f, -outer, tooth, outer));
                    g2.rotate(Math.PI / 4);
                }
                float body = MainWindow.px(6), hole = MainWindow.px(2) + 0.5f;
                g2.fill(new Ellipse2D.Float(-body, -body, body * 2, body * 2));
                g2.setColor(bg);
                g2.fill(new Ellipse2D.Float(-hole, -hole, hole * 2, hole * 2));
            }
            g2.dispose();
        }
    }

    // ── Tarjetas y páginas ────────────────────────────────────────────────

    /**
     * Tarjeta blanca con esquinas redondeadas, sombra suave y una franja de
     * acento opcional a la izquierda. Usa {@link BorderLayout}.
     */
    public static class Card extends JPanel {
        private final Color accent;
        private int     maxWidth = Integer.MAX_VALUE;
        private boolean fitHeight;

        static int shadow() { return MainWindow.px(4); }

        public Card(Color accent, int padV, int padH) {
            super(new BorderLayout());
            this.accent = accent;
            setOpaque(false);
            int s = shadow();
            int strip = accent != null ? MainWindow.px(4) : 0;
            setBorder(new EmptyBorder(s + padV, s + padH + strip, s + padV, s + padH));
        }

        /** Ancho máximo dentro de un BoxLayout. */
        public Card maxWidth(int w) { this.maxWidth = w; return this; }

        /** En un BoxLayout, no estirarse en vertical más allá de su contenido. */
        public Card fitHeight() { this.fitHeight = true; return this; }

        @Override public Dimension getMaximumSize() {
            return new Dimension(maxWidth, fitHeight ? getPreferredSize().height : Integer.MAX_VALUE);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = prepare(g);
            int s = shadow(), r = radius();
            int w = getWidth() - 2 * s, h = getHeight() - 2 * s;
            for (int i = s; i >= 1; i--) {
                g2.setColor(new Color(0, 0, 0, Math.max(2, 14 - i * 3)));
                g2.fill(new RoundRectangle2D.Float(s - i, s - i + 1, w + 2f * i, h + 2f * i,
                                                   r + 2f * i, r + 2f * i));
            }
            Shape body = new RoundRectangle2D.Float(s, s, w, h, r, r);
            g2.setColor(MainWindow.WHITE);
            g2.fill(body);
            if (accent != null) {
                Shape clip = g2.getClip();
                g2.clip(body);
                g2.setColor(accent);
                g2.fillRect(s, s, MainWindow.px(4), h);
                g2.setClip(clip);
            }
            g2.setColor(CARD_BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(s + 0.5f, s + 0.5f, w - 1f, h - 1f, r, r));
            g2.dispose();
        }
    }

    /** Tarjeta con el padding estándar de formulario. */
    static Card card(Color accent, JComponent inner) {
        Card c = new Card(accent, MainWindow.px(24), MainWindow.px(28));
        c.add(inner, BorderLayout.CENTER);
        return c;
    }

    /** Columna vertical centrada que no supera {@code maxWidth} ni se estira en alto. */
    static JPanel column(int maxWidth) {
        JPanel col = new JPanel() {
            @Override public Dimension getMaximumSize() {
                return new Dimension(maxWidth, getPreferredSize().height);
            }
        };
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);
        col.setAlignmentX(Component.CENTER_ALIGNMENT);
        return col;
    }

    /** Contenedor desplazable que ocupa el ancho visible y centra en vertical si sobra alto. */
    static final class Page extends JPanel implements Scrollable {
        Page() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return MainWindow.px(16); }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return o == SwingConstants.VERTICAL ? r.height : r.width;
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            Container p = getParent();
            return p instanceof JViewport && p.getHeight() > getPreferredSize().height;
        }
    }

    /**
     * Página centrada con desplazamiento vertical cuando la ventana es pequeña.
     *
     * @param bg fondo de la página, o {@code null} para transparente
     */
    static JScrollPane page(JComponent column, Color bg) {
        Page p = new Page();
        p.setBorder(new EmptyBorder(MainWindow.px(32), MainWindow.px(40),
                                    MainWindow.px(32), MainWindow.px(40)));
        p.add(Box.createVerticalGlue());
        p.add(column);
        p.add(Box.createVerticalGlue());

        JScrollPane sp = new JScrollPane(p,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(MainWindow.px(16));
        if (bg != null) {
            sp.getViewport().setBackground(bg);
        } else {
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
        }
        return sp;
    }

    // ── Textos ────────────────────────────────────────────────────────────

    /** Encabezado de página: título grande con barra naranja y subtítulo opcional. */
    static JPanel pageHeader(String title, String subtitle) {
        JLabel t = new JLabel(title);
        t.setFont(MainWindow.font(Font.BOLD, 18));
        t.setForeground(MainWindow.MINE_SHAFT);

        JPanel p = new JPanel(new BorderLayout(0, MainWindow.px(4)));
        p.setOpaque(false);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setBorder(new CompoundBorder(
            new MatteBorder(0, MainWindow.px(4), 0, 0, MainWindow.FLUSH_ORANGE),
            new EmptyBorder(MainWindow.px(2), MainWindow.px(14), MainWindow.px(2), 0)));
        p.add(t, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(MainWindow.font(Font.PLAIN, 12));
            s.setForeground(MainWindow.MID_GRAY);
            p.add(s, BorderLayout.CENTER);
        }
        return p;
    }

    /** Título dentro de una tarjeta. */
    static JLabel cardTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(MainWindow.font(Font.BOLD, 14));
        l.setForeground(MainWindow.MINE_SHAFT);
        return l;
    }

    /** Etiqueta de campo de formulario. */
    static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(MainWindow.font(Font.BOLD, 11));
        l.setForeground(MainWindow.MINE_SHAFT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Texto de ayuda bajo un campo (gris medio: legible sobre blanco). */
    static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(MainWindow.font(Font.PLAIN, 11));
        l.setForeground(MainWindow.MID_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Línea separadora horizontal de 1 px. */
    static JPanel hRule() {
        JPanel p = new JPanel();
        p.setBackground(RULE);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.setPreferredSize(new Dimension(0, 1));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /** Fila transparente de botones. */
    static JPanel buttonRow(int align, Component... buttons) {
        JPanel p = new JPanel(new FlowLayout(align, 0, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int i = 0; i < buttons.length; i++) {
            if (i > 0) p.add(Box.createHorizontalStrut(MainWindow.px(10)));
            p.add(buttons[i]);
        }
        return p;
    }

    // ── Campos de texto ───────────────────────────────────────────────────

    /** Borde redondeado de 1 px con padding interior. */
    static final class RoundBorder implements Border {
        private final Color color;
        private final Insets insets;

        RoundBorder(Color color, int padV, int padH) {
            this.color  = color;
            this.insets = new Insets(padV, padH, padV, padH);
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = prepare(g);
            g2.setColor(c.isFocusOwner() ? MainWindow.MALIBU : color);
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1f, h - 1f,
                                               radius() - 2, radius() - 2));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return (Insets) insets.clone(); }
        @Override public boolean isBorderOpaque() { return false; }
    }

    /** Campo de texto con fondo y borde redondeados (independiente del Look &amp; Feel). */
    static final class TextField extends JTextField {
        TextField() {
            setOpaque(false);
            setFont(MainWindow.font(Font.PLAIN, 12));
            setForeground(MainWindow.MINE_SHAFT);
            setBackground(FIELD_BG);
            setBorder(new RoundBorder(MainWindow.SILVER, MainWindow.px(6), MainWindow.px(10)));
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
                @Override public void focusLost(java.awt.event.FocusEvent e)   { repaint(); }
            });
        }
        @Override public void updateUI() {
            setUI(new BasicTextFieldUI());
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = prepare(g);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(),
                                               radius() - 2, radius() - 2));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Tablas ────────────────────────────────────────────────────────────

    /** Renderer base de celdas: padding, filas alternas y texto oscuro. */
    public static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setBorder(new EmptyBorder(0, MainWindow.px(12), 0, MainWindow.px(12)));
            setFont(t.getFont());
            if (!sel) {
                setBackground(row % 2 == 0 ? MainWindow.WHITE : ROW_ALT);
                setForeground(MainWindow.MINE_SHAFT);
            }
            return this;
        }
    }

    /** Renderer de encabezados: fondo gris claro, negrita y línea inferior. */
    static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() { setOpaque(true); }

        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            setText(v != null ? v.toString() : "");
            setFont(MainWindow.font(Font.BOLD, 11));
            setForeground(MainWindow.MINE_SHAFT);
            setBackground(HEADER_BG);
            setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, MainWindow.SILVER),
                new EmptyBorder(MainWindow.px(9), MainWindow.px(12), MainWindow.px(9), MainWindow.px(12))));
            int align = SwingConstants.LEADING;
            if (t != null && col >= 0) {
                TableCellRenderer r = t.getColumnModel().getColumn(col).getCellRenderer();
                if (r instanceof JLabel) align = ((JLabel) r).getHorizontalAlignment();
            }
            setHorizontalAlignment(align);
            setToolTipText(getText());
            return this;
        }
    }

    /** Aplica el estilo común a una tabla de resultados. */
    static void styleTable(JTable t) {
        t.setFont(MainWindow.font(Font.PLAIN, 12));
        t.setRowHeight(MainWindow.px(30));
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(MainWindow.WHITE);
        t.setSelectionBackground(SELECTION);
        t.setSelectionForeground(MainWindow.MINE_SHAFT);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        t.setDefaultRenderer(Object.class, new CellRenderer());
        t.setDefaultRenderer(Number.class, new CellRenderer());
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new HeaderRenderer());
    }

    /** Tarjeta que envuelve una tabla con su encabezado y, opcionalmente, una fila superior. */
    static Card tableCard(JTable t, JComponent top) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(MainWindow.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(MainWindow.px(16));
        JPanel corner = new JPanel();
        corner.setBackground(HEADER_BG);
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);

        Card c = new Card(null, MainWindow.px(3), MainWindow.px(3));
        if (top != null) c.add(top, BorderLayout.NORTH);
        c.add(sp, BorderLayout.CENTER);
        return c;
    }
}
