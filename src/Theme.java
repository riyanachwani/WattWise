import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractButton;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.text.JTextComponent;

/**
 * The WattWise look, "Midnight and Volt": a deep midnight navy for structure
 * and an electric lime accent for the actions that matter, on a soft
 * off-white canvas.
 *
 * Screens are still laid out in the NetBeans form designer; {@link #apply}
 * restyles them when they open, so colours, fonts and shapes live in one
 * place instead of in every generated form.
 */
public final class Theme {

    // Palette
    public static final Color MIDNIGHT = new Color(0x11182B);
    public static final Color MIDNIGHT_SOFT = new Color(0x223152);
    public static final Color VOLT = new Color(0xC5F04A);
    public static final Color VOLT_HOVER = new Color(0xB2DE33);
    public static final Color VOLT_DEEP = new Color(0x6F9414);
    public static final Color CANVAS = new Color(0xF2F4EC);
    public static final Color CARD = Color.WHITE;
    public static final Color FIELD = new Color(0xF8F9F4);
    public static final Color BORDER = new Color(0xD7DCCD);
    public static final Color TEXT = MIDNIGHT;
    public static final Color MUTED = new Color(0x5A6378);
    public static final Color ON_DARK = new Color(0xE9EDF5);
    public static final Color DANGER = new Color(0xD64545);
    public static final Color DANGER_HOVER = new Color(0xBC3434);

    static final int RADIUS = 14;

    private static final String[] FONT_PREFERENCE = {"Inter", "Segoe UI", "Helvetica Neue", "Roboto", "Noto Sans"};
    private static String family;

    private Theme() {
    }

    /** The first preferred font installed on this machine. */
    public static synchronized String fontFamily() {
        if (family == null) {
            Set<String> installed = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            family = Font.SANS_SERIF;
            for (String candidate : FONT_PREFERENCE) {
                if (installed.contains(candidate)) {
                    family = candidate;
                    break;
                }
            }
        }
        return family;
    }

    public static Font font(int style, float size) {
        return new Font(fontFamily(), style, Math.round(size));
    }

    /** Restyles a screen built in the form designer and sets its window title. */
    public static void apply(JFrame frame, String title) {
        frame.setTitle(title == null ? "WattWise" : "WattWise - " + title);
        URL icon = Theme.class.getResource("/illustrations/icon.png");
        if (icon != null) {
            frame.setIconImage(new ImageIcon(icon).getImage());
        }
        Container content = frame.getContentPane();
        content.setBackground(CANVAS);
        if (content instanceof JComponent jc) {
            jc.setOpaque(true);
        }
        style(content, false);
        frame.repaint();
    }

    private static void style(Container container, boolean inNav) {
        for (Component c : container.getComponents()) {
            if (c instanceof JPanel panel) {
                if (isNavBar(panel)) {
                    styleNavBar(panel);
                    style(panel, true);
                    continue;
                }
                stylePanel(panel);
                style(panel, inNav);
            } else if (c instanceof JButton button) {
                if (inNav) {
                    navButton(button, "Log out".equalsIgnoreCase(button.getText()));
                } else {
                    primary(button);
                }
            } else if (c instanceof JTextComponent text) {
                styleText(text);
            } else if (c instanceof JScrollPane scroll) {
                scroll.setBorder(new RoundedBorder(BORDER, 1, RADIUS, new Insets(8, 10, 8, 10)));
                scroll.setBackground(CARD);
                scroll.getViewport().setBackground(CARD);
                if (scroll.getViewport().getView() instanceof JTextComponent text) {
                    styleText(text);
                }
            } else if (c instanceof JLabel label) {
                styleLabel(label, inNav);
            } else if (c instanceof Container nested) {
                style(nested, inNav);
            }
        }
    }

    private static boolean isNavBar(JPanel panel) {
        for (Component c : panel.getComponents()) {
            if (c instanceof AbstractButton b && "Log out".equalsIgnoreCase(b.getText())) {
                return true;
            }
        }
        return false;
    }

    private static void styleNavBar(JPanel panel) {
        panel.setOpaque(true);
        panel.setBackground(MIDNIGHT);
        panel.setBorder(null);
    }

    private static void stylePanel(JPanel panel) {
        Border border = panel.getBorder();
        if (border instanceof TitledBorder titled) {
            Insets insets = titled.getBorderInsets(panel);
            panel.setBorder(new CardBorder(titled.getTitle(), insets));
            panel.setOpaque(false);
        } else {
            panel.setOpaque(true);
            panel.setBackground(CARD);
            panel.setBorder(new RoundedBorder(BORDER, 1, RADIUS, new Insets(2, 2, 2, 2)));
        }
    }

    private static void styleLabel(JLabel label, boolean inNav) {
        boolean filler = label.getIcon() == null
                && (label.getText() == null || label.getText().isBlank());
        if (filler) {
            // Full-window white labels were used as backgrounds.
            label.setOpaque(false);
            return;
        }
        if (inNav) {
            label.setForeground(VOLT);
            label.setFont(font(Font.BOLD, 20f));
            label.setText("<html><span style='letter-spacing:2px'>WATT</span>"
                    + "<span style='color:#FFFFFF'>WISE</span></html>");
            return;
        }
        if (label.getIcon() != null) {
            label.setOpaque(false);
            return;
        }
        Font current = label.getFont();
        boolean heading = current != null && current.getSize() >= 22;
        label.setForeground(heading ? TEXT : MUTED);
        label.setFont(font(heading ? Font.BOLD : Font.PLAIN, heading ? current.getSize() * 0.8f : 15f));
    }

    private static void styleText(JTextComponent text) {
        if (text instanceof JTextArea area) {
            area.setFont(font(Font.PLAIN, 17f));
            area.setForeground(TEXT);
            area.setBackground(CARD);
            area.setBorder(new EmptyBorder(6, 6, 6, 6));
            return;
        }
        text.setFont(font(Font.PLAIN, 16f));
        text.setForeground(TEXT);
        text.setCaretColor(MIDNIGHT);
        text.setSelectionColor(VOLT);
        text.setSelectedTextColor(MIDNIGHT);
        text.setOpaque(true);
        refreshField(text, false);
        text.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                refreshField(text, true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                refreshField(text, false);
            }
        });
        text.addPropertyChangeListener("editable", e -> refreshField(text, text.isFocusOwner()));
    }

    private static void refreshField(JTextComponent text, boolean focused) {
        boolean readOnly = !text.isEditable();
        text.setBackground(readOnly ? CANVAS : FIELD);
        Color line = focused && !readOnly ? VOLT_DEEP : BORDER;
        int width = focused && !readOnly ? 2 : 1;
        int pad = 12 - width;
        text.setBorder(new RoundedBorder(line, width, 10, new Insets(pad - 4, pad, pad - 4, pad)));
    }

    /** Lime filled button for the main action on a screen. */
    public static void primary(AbstractButton button) {
        flat(button, VOLT, VOLT_HOVER, MIDNIGHT, null);
        button.setFont(font(Font.BOLD, 16f));
    }

    /** Outlined button for a second, less important action. */
    public static void secondary(AbstractButton button) {
        flat(button, CARD, CANVAS, MIDNIGHT, MIDNIGHT);
        button.setFont(font(Font.BOLD, 15f));
    }

    /** Red button for actions that remove data. */
    public static void danger(AbstractButton button) {
        flat(button, DANGER, DANGER_HOVER, Color.WHITE, null);
        button.setFont(font(Font.BOLD, 16f));
    }

    private static void navButton(AbstractButton button, boolean logout) {
        if (logout) {
            flat(button, MIDNIGHT, MIDNIGHT_SOFT, VOLT, VOLT);
        } else {
            flat(button, MIDNIGHT, MIDNIGHT_SOFT, ON_DARK, null);
        }
        button.setFont(font(Font.BOLD, 15f));
    }

    private static void flat(AbstractButton button, Color fill, Color hover, Color text, Color outline) {
        button.setUI(new PillButtonUI());
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(new EmptyBorder(6, 16, 6, 16));
        button.setForeground(text);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.putClientProperty("ww.fill", fill);
        button.putClientProperty("ww.hover", hover);
        button.putClientProperty("ww.outline", outline);
        for (java.awt.event.MouseListener l : button.getMouseListeners()) {
            if (l instanceof HoverRepaint) {
                button.removeMouseListener(l);
            }
        }
        button.addMouseListener(new HoverRepaint());
    }

    /** Repaints a button when the pointer enters or leaves it. */
    private static final class HoverRepaint extends MouseAdapter {
        @Override
        public void mouseEntered(MouseEvent e) {
            e.getComponent().repaint();
        }

        @Override
        public void mouseExited(MouseEvent e) {
            e.getComponent().repaint();
        }
    }

    /** Paints buttons as rounded pills using the colours stored on them. */
    static final class PillButtonUI extends BasicButtonUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean hot = b.getModel().isRollover() || b.getModel().isPressed();
            Color fill = (Color) b.getClientProperty(hot ? "ww.hover" : "ww.fill");
            Color outline = (Color) b.getClientProperty("ww.outline");
            int arc = Math.min(c.getHeight(), 2 * RADIUS);
            if (fill != null) {
                g2.setColor(b.isEnabled() ? fill : BORDER);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arc, arc);
            }
            if (outline != null) {
                g2.setColor(outline);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, arc, arc);
            }
            g2.dispose();
            super.paint(g, c);
        }
    }

    /** A rounded outline with inner padding. */
    static final class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;
        private final Insets padding;

        RoundedBorder(Color color, int thickness, int radius, Insets padding) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            float half = thickness / 2f;
            g2.draw(new java.awt.geom.RoundRectangle2D.Float(x + half, y + half,
                    w - thickness, h - thickness, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(padding.top + thickness, padding.left + thickness,
                    padding.bottom + thickness, padding.right + thickness);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            Insets i = getBorderInsets(c);
            insets.set(i.top, i.left, i.bottom, i.right);
            return insets;
        }
    }

    /**
     * Turns a titled form panel into a white card with a bold heading and a
     * lime accent bar. It keeps the old border's insets so the designer
     * layout inside the panel stays where it was.
     */
    static final class CardBorder extends AbstractBorder {
        private final String title;
        private final Insets insets;

        CardBorder(String title, Insets insets) {
            this.title = title;
            this.insets = new Insets(insets.top, Math.max(insets.left, 4),
                    Math.max(insets.bottom, 4), Math.max(insets.right, 4));
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font headingFont = font(Font.BOLD, Math.min(32f, insets.top * 0.62f));
            g2.setFont(headingFont);
            FontMetrics fm = g2.getFontMetrics();
            int cardTop = y + Math.max(insets.top - 10, fm.getHeight());
            int baseline = cardTop - (cardTop - y - fm.getAscent() + fm.getDescent()) / 2 - fm.getDescent();

            // Heading with a lime bar in front of it.
            g2.setColor(VOLT);
            g2.fillRoundRect(x + 6, baseline - fm.getAscent() + 6, 6, fm.getAscent() - 6, 6, 6);
            g2.setColor(TEXT);
            g2.drawString(title == null ? "" : title, x + 22, baseline);

            // White card under the content.
            g2.setColor(CARD);
            g2.fillRoundRect(x, cardTop, w - 1, h - (cardTop - y) - 1, 2 * RADIUS, 2 * RADIUS);
            g2.setColor(BORDER);
            g2.drawRoundRect(x, cardTop, w - 1, h - (cardTop - y) - 1, 2 * RADIUS, 2 * RADIUS);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) insets.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(insets.top, insets.left, insets.bottom, insets.right);
            return i;
        }
    }
}
