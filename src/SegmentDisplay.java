import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.swing.JComponent;

/**
 * A seven-segment LCD readout like the one on an electricity meter. Unlit
 * segments stay faintly visible, the way they do on a real display.
 * Shows digits, a decimal point, minus and blank.
 */
public class SegmentDisplay extends JComponent {

    //  a
    // f b
    //  g
    // e c
    //  d
    private static final String[] SEGMENTS = {
        "abcdef", "bc", "abdeg", "abcdg", "bcfg", "acdfg", "acdefg", "abc", "abcdefg", "abcdfg"
    };

    private final int digits;
    private final int digitHeight;
    private String value = "";
    private Color lit = Ui.LCD_INK;
    private Color ghost = Ui.LCD_GHOST;
    private Color background = Ui.LCD;
    private boolean framed = true;

    public SegmentDisplay(int digits, int digitHeight) {
        this.digits = digits;
        this.digitHeight = digitHeight;
        setOpaque(false);
    }

    /** Sets the text to show, right aligned. Characters other than 0-9, '.', '-' show as blank. */
    public void setValue(String value) {
        this.value = value == null ? "" : value;
        repaint();
    }

    public String getValue() {
        return value;
    }

    /** Draws only the segments, with no LCD window behind them. */
    public void setFramed(boolean framed) {
        this.framed = framed;
        repaint();
    }

    public void setColors(Color lit, Color ghost, Color background) {
        this.lit = lit;
        this.ghost = ghost;
        this.background = background;
        repaint();
    }

    private int digitWidth() {
        return Math.round(digitHeight * 0.56f);
    }

    private int spacing() {
        return Math.max(4, Math.round(digitHeight * 0.18f));
    }

    private int pad() {
        return framed ? Math.max(8, digitHeight / 4) : 0;
    }

    @Override
    public Dimension getPreferredSize() {
        int w = digits * digitWidth() + (digits - 1) * spacing() + pad() * 2;
        return new Dimension(w, digitHeight + pad() * 2);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    /** Splits the value into one cell per digit, folding each '.' onto the digit before it. */
    static Cell[] cells(String value, int digits) {
        java.util.List<Cell> list = new java.util.ArrayList<>();
        for (char ch : value.toCharArray()) {
            if (ch == '.' && !list.isEmpty() && !list.get(list.size() - 1).dot) {
                Cell last = list.remove(list.size() - 1);
                list.add(new Cell(last.ch, true));
            } else if (ch == '.') {
                list.add(new Cell(' ', true));
            } else {
                list.add(new Cell(ch, false));
            }
        }
        Cell[] out = new Cell[digits];
        int offset = digits - list.size();
        for (int i = 0; i < digits; i++) {
            int src = i - offset;
            out[i] = src >= 0 && src < list.size() ? list.get(src) : new Cell(' ', false);
        }
        return out;
    }

    record Cell(char ch, boolean dot) {

        String segments() {
            if (ch >= '0' && ch <= '9') {
                return SEGMENTS[ch - '0'];
            }
            return ch == '-' ? "g" : "";
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.smooth(g);
        Dimension size = getPreferredSize();
        int ox = (getWidth() - size.width) / 2;
        int oy = (getHeight() - size.height) / 2;
        if (framed) {
            g2.setColor(background);
            g2.fillRect(ox, oy, size.width, size.height);
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillRect(ox, oy, size.width, 3);
            g2.fillRect(ox, oy, 3, size.height);
            g2.setColor(new Color(255, 255, 255, 50));
            g2.fillRect(ox, oy + size.height - 2, size.width, 2);
        }
        Cell[] cells = cells(value, digits);
        int x = ox + pad();
        int y = oy + pad();
        for (Cell cell : cells) {
            drawDigit(g2, x, y, cell);
            x += digitWidth() + spacing();
        }
        g2.dispose();
    }

    private void drawDigit(Graphics2D g2, int x, int y, Cell cell) {
        int w = digitWidth();
        int h = digitHeight;
        int t = Math.max(3, Math.round(h * 0.11f));
        int half = h / 2;
        String on = cell.segments();
        drawSeg(g2, on.indexOf('a') >= 0, horizontal(x, y, w, t));
        drawSeg(g2, on.indexOf('g') >= 0, horizontal(x, y + half - t / 2, w, t));
        drawSeg(g2, on.indexOf('d') >= 0, horizontal(x, y + h - t, w, t));
        drawSeg(g2, on.indexOf('f') >= 0, vertical(x, y, half, t));
        drawSeg(g2, on.indexOf('b') >= 0, vertical(x + w - t, y, half, t));
        drawSeg(g2, on.indexOf('e') >= 0, vertical(x, y + half, half, t));
        drawSeg(g2, on.indexOf('c') >= 0, vertical(x + w - t, y + half, half, t));
        g2.setColor(cell.dot ? lit : ghost);
        int dot = t + 1;
        g2.fillRect(x + w + (spacing() - dot) / 2, y + h - dot, dot, dot);
    }

    private void drawSeg(Graphics2D g2, boolean on, Polygon p) {
        g2.setColor(on ? lit : ghost);
        g2.fillPolygon(p);
    }

    private static Polygon horizontal(int x, int y, int w, int t) {
        int hgap = 1;
        int m = t / 2;
        return new Polygon(
                new int[]{x + hgap + m, x + w - hgap - m, x + w - hgap, x + w - hgap - m, x + hgap + m, x + hgap},
                new int[]{y, y, y + m, y + t, y + t, y + m}, 6);
    }

    private static Polygon vertical(int x, int y, int len, int t) {
        int vgap = 1;
        int m = t / 2;
        return new Polygon(
                new int[]{x + m, x + t, x + t, x + m, x, x},
                new int[]{y + vgap, y + vgap + m, y + len - vgap - m, y + len - vgap, y + len - vgap - m, y + vgap + m}, 6);
    }
}
