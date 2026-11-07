import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicTextAreaUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.text.JTextComponent;

/**
 * The "High Voltage" look: graphite panels like a meter housing, a warm
 * concrete background, signal yellow for anything you can press, and an
 * LCD green-grey for readouts. Corners stay sharp on purpose.
 */
public final class Ui {

    public static final Color GRAPHITE = new Color(0x15181B);
    public static final Color GRAPHITE_RAISED = new Color(0x23272C);
    public static final Color GRAPHITE_LINE = new Color(0x343A40);
    public static final Color ON_GRAPHITE = new Color(0xF2F0EA);
    public static final Color ON_GRAPHITE_MUTED = new Color(0x8D9298);
    public static final Color CONCRETE = new Color(0xECEAE4);
    public static final Color PAPER = new Color(0xFBFAF6);
    public static final Color INK = new Color(0x15181B);
    public static final Color MUTED = new Color(0x6B6A64);
    public static final Color LINE = new Color(0xD3CFC5);
    public static final Color SIGNAL = new Color(0xFFCE1F);
    public static final Color SIGNAL_DEEP = new Color(0xE5B300);
    public static final Color LCD = new Color(0xA9B79A);
    public static final Color LCD_INK = new Color(0x1B2416);
    public static final Color LCD_GHOST = new Color(27, 36, 22, 26);
    public static final Color ALERT = new Color(0xC8361E);
    public static final Color GOOD = new Color(0x2F7D4F);

    private Ui() {
    }

    /**
     * Tunes Nimbus, used for message boxes and the file chooser, to the
     * WattWise colours and fonts. Call before setting the look and feel.
     */
    public static void tuneSystemDialogs() {
        javax.swing.UIManager.put("control", CONCRETE);
        javax.swing.UIManager.put("nimbusBase", GRAPHITE);
        javax.swing.UIManager.put("nimbusBlueGrey", new Color(0xA7A398));
        javax.swing.UIManager.put("nimbusFocus", SIGNAL_DEEP);
        javax.swing.UIManager.put("nimbusSelectionBackground", SIGNAL);
        javax.swing.UIManager.put("nimbusSelectedText", GRAPHITE);
        javax.swing.UIManager.put("nimbusLightBackground", PAPER);
        javax.swing.UIManager.put("text", INK);
        javax.swing.UIManager.put("defaultFont", Fonts.body(14f));
        javax.swing.UIManager.put("OptionPane.messageFont", Fonts.body(15f));
        javax.swing.UIManager.put("OptionPane.buttonFont", Fonts.condensedBold(15f));
    }

    /** Turns on anti-aliasing for shapes and text. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** A font with extra letter spacing, for small uppercase labels. */
    public static Font tracked(Font font, float tracking) {
        return font.deriveFont(Map.of(TextAttribute.TRACKING, tracking));
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** A small spaced-out uppercase caption, like the print on a meter. */
    public static JLabel caption(String text, Color color) {
        return label(text.toUpperCase(), tracked(Fonts.condensed(12.5f), 0.12f), color);
    }

    /** A plain panel with no background of its own. */
    public static JPanel clear() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel column() {
        JPanel panel = clear();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    public static JPanel row() {
        JPanel panel = clear();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        return panel;
    }

    /** Fixed space. Left aligned, so it doesn't push left-aligned neighbours off line. */
    public static JComponent gap(int size) {
        Box.Filler filler = new Box.Filler(new Dimension(size, size), new Dimension(size, size), new Dimension(size, size));
        filler.setAlignmentX(Component.LEFT_ALIGNMENT);
        return filler;
    }

    /** Space that grows to fill a column, left aligned. */
    public static JComponent vglue() {
        Box.Filler filler = new Box.Filler(new Dimension(0, 0), new Dimension(0, 0), new Dimension(0, Short.MAX_VALUE));
        filler.setAlignmentX(Component.LEFT_ALIGNMENT);
        return filler;
    }

    /** Text that wraps to the width it is given. */
    public static JTextArea paragraph(String text, Font font, Color color) {
        JTextArea area = new JTextArea(text) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        area.setUI(new BasicTextAreaUI());
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setHighlighter(null);
        area.setFont(font);
        area.setForeground(color);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    /** A borderless vertical scroller whose content always fits the width. */
    public static javax.swing.JScrollPane scroller(JComponent content) {
        class Track extends JPanel implements javax.swing.Scrollable {
            Track() {
                super(new java.awt.BorderLayout());
                setOpaque(false);
                add(content, java.awt.BorderLayout.NORTH);
            }

            @Override
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            @Override
            public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientation, int direction) {
                return 16;
            }

            @Override
            public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientation, int direction) {
                return r.height - 32;
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                return false;
            }
        }
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(new Track());
        scroll.setUI(new javax.swing.plaf.basic.BasicScrollPaneUI());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /** A readout with its unit sitting on the bottom line beside it. */
    public static JPanel withUnit(JComponent readout, String unit, Color unitColor) {
        JPanel box = clear();
        box.setLayout(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.anchor = java.awt.GridBagConstraints.SOUTHWEST;
        box.add(readout, c);
        c.insets = new Insets(0, 12, 0, 0);
        box.add(label(unit, Fonts.condensedBold(26f), unitColor), c);
        box.setMaximumSize(box.getPreferredSize());
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        return box;
    }

    public static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    /** Draws a lightning bolt inside the given box. */
    public static Shape bolt(double x, double y, double w, double h) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x + w * 0.62, y);
        p.lineTo(x + w * 0.08, y + h * 0.58);
        p.lineTo(x + w * 0.46, y + h * 0.58);
        p.lineTo(x + w * 0.34, y + h);
        p.lineTo(x + w * 0.92, y + h * 0.40);
        p.lineTo(x + w * 0.54, y + h * 0.40);
        p.closePath();
        return p;
    }

    /** Yellow and black diagonal stripes, as on electrical warning tape. */
    public static void hazard(Graphics2D g, int x, int y, int w, int h, int band) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clipRect(x, y, w, h);
        g2.setColor(SIGNAL);
        g2.fillRect(x, y, w, h);
        g2.setColor(GRAPHITE);
        for (int i = x - h; i < x + w + h; i += band * 2) {
            Polygon stripe = new Polygon(
                    new int[]{i, i + band, i + band + h, i + h},
                    new int[]{y + h, y + h, y, y}, 4);
            g2.fillPolygon(stripe);
        }
        g2.dispose();
    }

    /** A strip of hazard tape as a component. */
    public static JComponent hazardStrip(int height) {
        JComponent strip = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                hazard(g2, 0, 0, getWidth(), getHeight(), 10);
                g2.dispose();
            }
        };
        strip.setPreferredSize(new Dimension(10, height));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        strip.setMinimumSize(new Dimension(10, height));
        return strip;
    }

    /** The WattWise mark: a yellow bolt on a graphite square. */
    public static JComponent boltMark(int size) {
        JComponent mark = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int s = Math.min(getWidth(), getHeight());
                g2.setColor(SIGNAL);
                g2.fillRect(0, 0, s, s);
                g2.setColor(GRAPHITE);
                g2.fill(bolt(s * 0.22, s * 0.12, s * 0.56, s * 0.76));
                g2.dispose();
            }
        };
        Dimension d = new Dimension(size, size);
        mark.setPreferredSize(d);
        mark.setMinimumSize(d);
        mark.setMaximumSize(d);
        return mark;
    }

    /** The bolt mark at the sizes the system uses for window and taskbar icons. */
    public static java.util.List<java.awt.Image> windowIcons() {
        java.util.List<java.awt.Image> icons = new java.util.ArrayList<>();
        for (int size : new int[]{16, 32, 48, 64, 128}) {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = smooth(img.getGraphics());
            g2.setColor(SIGNAL);
            g2.fillRect(0, 0, size, size);
            g2.setColor(GRAPHITE);
            g2.fill(bolt(size * 0.22, size * 0.12, size * 0.56, size * 0.76));
            g2.dispose();
            icons.add(img);
        }
        return icons;
    }

    /** A sharp rectangular button. Primary is signal yellow, the other kind is outlined. */
    public static final class Button extends JButton {

        public enum Kind { PRIMARY, OUTLINE, OUTLINE_ON_DARK, QUIET }

        private final Kind kind;
        private boolean hover;

        public Button(String text, Kind kind) {
            super(text.toUpperCase());
            this.kind = kind;
            setFont(tracked(Fonts.condensedBold(kind == Kind.QUIET ? 13f : 16f), 0.08f));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(0, 0, 0, 0));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        public Button(String text) {
            this(text, Kind.PRIMARY);
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            FontMetrics fm = getFontMetrics(getFont());
            int padX = kind == Kind.QUIET ? 10 : 22;
            int h = kind == Kind.QUIET ? 30 : 44;
            return new Dimension(fm.stringWidth(getText()) + padX * 2, h);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth();
            int h = getHeight();
            boolean pressed = getModel().isArmed() && getModel().isPressed();
            Color text;
            switch (kind) {
                case PRIMARY -> {
                    g2.setColor(!isEnabled() ? LINE : (hover || pressed) ? SIGNAL_DEEP : SIGNAL);
                    g2.fillRect(0, 0, w, h);
                    g2.setColor(GRAPHITE);
                    g2.fillRect(0, h - 3, w, 3);
                    text = isEnabled() ? GRAPHITE : MUTED;
                }
                case OUTLINE -> {
                    if (hover) {
                        g2.setColor(GRAPHITE);
                        g2.fillRect(0, 0, w, h);
                    }
                    g2.setColor(GRAPHITE);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRect(1, 1, w - 2, h - 2);
                    text = hover ? SIGNAL : GRAPHITE;
                }
                case OUTLINE_ON_DARK -> {
                    if (hover) {
                        g2.setColor(SIGNAL);
                        g2.fillRect(0, 0, w, h);
                    }
                    g2.setColor(SIGNAL);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRect(1, 1, w - 2, h - 2);
                    text = hover ? GRAPHITE : SIGNAL;
                }
                default -> {
                    text = hover ? INK : MUTED;
                }
            }
            g2.setFont(getFont());
            g2.setColor(text);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent() - (kind == Kind.PRIMARY ? 1 : 0);
            g2.drawString(getText(), tx, ty);
            if (kind == Kind.QUIET && hover) {
                g2.fillRect(tx, ty + 3, fm.stringWidth(getText()), 2);
            }
            g2.dispose();
        }
    }

    /** A bottom-rule border that turns yellow while the field has focus. */
    private static final class UnderlineBorder extends AbstractBorder {

        private final JComponent field;
        private final Color idle;

        UnderlineBorder(JComponent field, Color idle) {
            this.field = field;
            this.idle = idle;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            boolean focused = field.isFocusOwner();
            g.setColor(focused ? SIGNAL_DEEP : idle);
            int thick = focused ? 3 : 2;
            g.fillRect(x, y + h - thick, w, thick);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 0, 8, 0);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(6, 0, 8, 0);
            return insets;
        }
    }

    private static <T extends JTextComponent> T underline(T field, boolean dark) {
        if (field instanceof JPasswordField) {
            field.setUI(new BasicPasswordFieldUI());
        } else {
            field.setUI(new BasicTextFieldUI());
        }
        field.setOpaque(false);
        field.setFont(Fonts.body(17f));
        field.setForeground(dark ? ON_GRAPHITE : INK);
        field.setCaretColor(dark ? SIGNAL : INK);
        field.setSelectionColor(SIGNAL);
        field.setSelectedTextColor(GRAPHITE);
        field.setBorder(new UnderlineBorder(field, dark ? GRAPHITE_LINE : LINE));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return field;
    }

    public static JTextField field() {
        return underline(new JTextField(), false);
    }

    public static JTextField darkField() {
        return underline(new JTextField(), true);
    }

    public static JPasswordField passwordField() {
        return underline(new JPasswordField(), false);
    }

    /** A caption above an input, stacked. */
    public static JPanel labelled(String caption, JComponent input) {
        JPanel box = column();
        box.add(left(caption(caption, MUTED)));
        box.add(left(input));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        return left(box);
    }

    /** A paper-coloured block with a hairline edge and an optional caption on top. */
    public static JPanel sheet(String caption) {
        JPanel sheet = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(PAPER);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(LINE);
                g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                if (caption != null) {
                    g.setColor(GRAPHITE);
                    g.fillRect(0, 0, 4, 34);
                }
            }
        };
        sheet.setOpaque(false);
        sheet.setBorder(BorderFactory.createEmptyBorder(caption == null ? 18 : 12, 20, 18, 20));
        return sheet;
    }

    /** A heading line for a sheet: the caption at left, anything else at right. */
    public static JPanel sheetHeader(String caption, JComponent right) {
        JPanel header = clear();
        header.setLayout(new java.awt.BorderLayout());
        JLabel title = label(caption.toUpperCase(), tracked(Fonts.condensedBold(15f), 0.10f), INK);
        header.add(title, java.awt.BorderLayout.WEST);
        if (right != null) {
            header.add(right, java.awt.BorderLayout.EAST);
        }
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return header;
    }
}
