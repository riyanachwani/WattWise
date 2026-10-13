import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The meter desk: type the reading from your meter, see the bill as a paper
 * stub, compare the reading with what your appliances should use, and watch
 * the last six months.
 */
public class MeterPage extends Page {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);

    final JTextField reading = Ui.darkField();
    private final SegmentDisplay display = new SegmentDisplay(7, 62);
    private final BillStub stub = new BillStub();
    private final StatTile appliancesTile = new StatTile("Appliances listed");
    private final StatTile estimateTile = new StatTile("Appliance estimate");
    private final StatTile biggestTile = new StatTile("Biggest load");
    private final StatTile gapTile = new StatTile("Unaccounted");
    private final HistoryChart chart = new HistoryChart();
    private final JLabel chartNote = Ui.label("", Fonts.body(14f), Ui.MUTED);

    public MeterPage() {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridy = 0;
        c.weightx = 0.6;
        c.weighty = 0;
        c.insets = new Insets(0, 0, 16, 16);
        add(buildDevice(), c);
        c.gridx = 1;
        c.weightx = 0.4;
        c.insets = new Insets(0, 0, 16, 0);
        add(stub, c);

        JPanel tiles = new JPanel(new GridLayout(1, 4, 14, 0));
        tiles.setOpaque(false);
        tiles.add(appliancesTile);
        tiles.add(estimateTile);
        tiles.add(biggestTile);
        tiles.add(gapTile);
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        c.weightx = 1;
        add(tiles, c);

        JPanel history = Ui.sheet("history");
        history.setLayout(new BorderLayout());
        history.add(Ui.sheetHeader("Monthly readings", chartNote), BorderLayout.NORTH);
        history.add(chart, BorderLayout.CENTER);
        c.gridy = 2;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 0);
        add(history, c);
    }

    @Override
    public String navLabel() {
        return "Meter";
    }

    @Override
    public String title() {
        return "Meter & bill";
    }

    @Override
    public String subtitle() {
        return "Enter this month's reading to see the bill and where the units went.";
    }

    private JComponent buildDevice() {
        JPanel device = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                g2.setColor(Ui.GRAPHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Ui.GRAPHITE_LINE);
                for (int[] p : new int[][]{{12, 12}, {getWidth() - 20, 12}, {12, getHeight() - 20}, {getWidth() - 20, getHeight() - 20}}) {
                    g2.fillOval(p[0], p[1], 8, 8);
                }
                g2.setColor(new Color(0xE0412A));
                g2.fillOval(getWidth() - 46, 32, 9, 9);
                g2.setColor(Ui.ON_GRAPHITE_MUTED);
                g2.setFont(Ui.tracked(Fonts.condensed(10.5f), 0.12f));
                g2.drawString("PULSE", getWidth() - 86, 41);
                g2.dispose();
            }
        };
        device.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        device.setPreferredSize(new Dimension(520, 292));

        JPanel top = Ui.column();
        top.add(Ui.left(Ui.caption("Single phase energy meter  ·  WW-01", Ui.ON_GRAPHITE_MUTED)));
        top.add(Ui.gap(14));
        top.add(Ui.withUnit(display, "kWh", Ui.SIGNAL));
        device.add(top, BorderLayout.NORTH);

        JPanel input = Ui.column();
        input.add(Ui.left(Ui.caption("Units on your meter this month", Ui.ON_GRAPHITE_MUTED)));
        JPanel line = Ui.row();
        reading.setFont(Fonts.condensedBold(24f));
        line.add(reading);
        line.add(Ui.gap(18));
        Ui.Button read = new Ui.Button("Read meter & bill");
        read.addActionListener(e -> readMeter());
        reading.addActionListener(e -> readMeter());
        line.add(read);
        input.add(Ui.left(line));
        device.add(input, BorderLayout.SOUTH);
        return device;
    }

    void readMeter() {
        String error = Validation.units(reading.getText());
        if (error != null) {
            Dialogs.warn(this, error);
            return;
        }
        double units = Validation.parseNumber(reading.getText());
        double cost = BillCalculator.costFor(units);
        try {
            new BillDao().save(Session.email(), units, cost);
            reading.setText("");
            if (shell != null) {
                shell.refreshAll();
            } else {
                refresh();
            }
        } catch (SQLException e) {
            Dialogs.databaseError(this, "save your meter reading", e);
        }
    }

    @Override
    public void refresh() {
        if (!Session.isLoggedIn()) {
            return;
        }
        try {
            BillDao bills = new BillDao();
            BillDao.Reading latest = bills.latest(Session.email());
            List<BillDao.MonthlyReading> history = bills.history(Session.email(), 6);
            List<ApplianceDao.Appliance> appliances = new ApplianceDao().list(Session.email());
            show(latest, history, appliances);
        } catch (SQLException e) {
            Dialogs.databaseError(this, "load your meter readings", e);
        }
    }

    void show(BillDao.Reading latest, List<BillDao.MonthlyReading> history, List<ApplianceDao.Appliance> appliances) {
        display.setValue(latest == null ? "-------" : String.format(Locale.ROOT, "%08.1f", latest.units()));
        stub.reading = latest;
        stub.repaint();

        double estimate = 0;
        for (ApplianceDao.Appliance a : appliances) {
            estimate += a.monthlyUnits();
        }
        estimate = BillCalculator.round(estimate);
        appliancesTile.set(String.valueOf(appliances.size()),
                appliances.isEmpty() ? "Add them on the Appliances page" : "on your list");
        estimateTile.set(BillCalculator.formatUnits(estimate) + " kWh",
                "about Rs " + BillCalculator.formatMoney(BillCalculator.costFor(estimate)) + " a month");
        if (appliances.isEmpty()) {
            biggestTile.set("-", "No appliances yet");
        } else {
            ApplianceDao.Appliance top = appliances.get(0);
            int share = estimate > 0 ? (int) Math.round(top.monthlyUnits() * 100 / estimate) : 0;
            biggestTile.set(top.name(), share + "% of the appliance estimate");
        }
        if (latest == null) {
            gapTile.set("-", "Read your meter first");
            gapTile.alert = false;
        } else {
            double gap = BillCalculator.round(latest.units() - estimate);
            if (gap >= 0) {
                gapTile.set(BillCalculator.formatUnits(gap) + " kWh", "on the meter but not on your list");
                gapTile.alert = latest.units() > 0 && gap / latest.units() > 0.25;
            } else {
                gapTile.set(BillCalculator.formatUnits(-gap) + " kWh", "more on your list than the meter shows");
                gapTile.alert = false;
            }
        }
        gapTile.repaint();

        chart.readings = history;
        chart.repaint();
        chartNote.setText(changeNote(history));
    }

    static String changeNote(List<BillDao.MonthlyReading> history) {
        if (history.size() < 2) {
            return history.isEmpty() ? "Your readings will build up here month by month." : "Next month's reading will show the change.";
        }
        BillDao.MonthlyReading last = history.get(history.size() - 1);
        BillDao.MonthlyReading before = history.get(history.size() - 2);
        if (before.units() <= 0) {
            return "";
        }
        double change = (last.units() - before.units()) * 100 / before.units();
        String month = before.date().format(MONTH);
        if (Math.abs(change) < 0.5) {
            return "Same as " + month;
        }
        return String.format(Locale.ROOT, "%s%.0f%% vs %s", change > 0 ? "+" : "-", Math.abs(change), month);
    }

    /** A small figure with a caption, like a label on a switchboard. */
    static final class StatTile extends JComponent {

        private final String caption;
        private String value = "-";
        private String note = "";
        boolean alert;

        StatTile(String caption) {
            this.caption = caption.toUpperCase(Locale.ROOT);
            setPreferredSize(new Dimension(200, 104));
        }

        void set(String value, String note) {
            this.value = value;
            this.note = note;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Ui.PAPER);
            g2.fillRect(0, 0, w, h);
            g2.setColor(Ui.LINE);
            g2.drawRect(0, 0, w - 1, h - 1);
            g2.setColor(alert ? Ui.ALERT : Ui.GRAPHITE);
            g2.fillRect(0, 0, w, 4);
            g2.setFont(Ui.tracked(Fonts.condensed(12f), 0.12f));
            g2.setColor(Ui.MUTED);
            g2.drawString(caption, 16, 28);
            g2.setFont(Fonts.condensedBold(30f));
            g2.setColor(alert ? Ui.ALERT : Ui.INK);
            g2.drawString(fit(g2, value, w - 32), 16, 64);
            g2.setFont(Fonts.body(13f));
            g2.setColor(Ui.MUTED);
            g2.drawString(fit(g2, note, w - 32), 16, 88);
            g2.dispose();
        }
    }

    /** Shortens text with an ellipsis so it fits the width. */
    static String fit(Graphics2D g2, String text, int width) {
        FontMetrics fm = g2.getFontMetrics();
        if (fm.stringWidth(text) <= width) {
            return text;
        }
        String s = text;
        while (s.length() > 1 && fm.stringWidth(s + "…") > width) {
            s = s.substring(0, s.length() - 1);
        }
        return s.trim() + "…";
    }

    /** The bill drawn as a torn-off paper slip with zigzag edges. */
    static final class BillStub extends JComponent {

        BillDao.Reading reading;

        BillStub() {
            setPreferredSize(new Dimension(340, 292));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int w = getWidth();
            int h = getHeight();
            int tooth = 8;
            Polygon paper = new Polygon();
            for (int x = 0; x <= w; x += tooth * 2) {
                paper.addPoint(x, tooth);
                paper.addPoint(Math.min(w, x + tooth), 0);
            }
            paper.addPoint(w, tooth);
            for (int x = w; x >= 0; x -= tooth * 2) {
                paper.addPoint(x, h - tooth);
                paper.addPoint(Math.max(0, x - tooth), h);
            }
            paper.addPoint(0, h - tooth);
            g2.setColor(new Color(0, 0, 0, 22));
            g2.translate(3, 3);
            g2.fillPolygon(paper);
            g2.translate(-3, -3);
            g2.setColor(Ui.PAPER);
            g2.fillPolygon(paper);

            int x = 26;
            int right = w - 26;
            int y = 44;
            g2.setColor(Ui.INK);
            g2.setFont(Ui.tracked(Fonts.condensedBold(19f), 0.10f));
            g2.drawString("ELECTRICITY BILL", x, y);
            g2.setFont(Ui.tracked(Fonts.condensed(11f), 0.12f));
            g2.setColor(Ui.MUTED);
            String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)).toUpperCase(Locale.ROOT);
            g2.drawString("WATTWISE ESTIMATE  ·  " + month, x, y + 18);
            y += 34;
            dashed(g2, x, right, y);

            if (reading == null) {
                g2.setFont(Fonts.body(15f));
                g2.setColor(Ui.MUTED);
                g2.drawString("No reading yet.", x, y + 40);
                g2.drawString("Type the units from your meter", x, y + 64);
                g2.drawString("and press Read meter & bill.", x, y + 86);
                g2.dispose();
                return;
            }
            y += 30;
            row(g2, "Units consumed", BillCalculator.formatUnits(reading.units()) + " kWh", x, right, y);
            y += 26;
            row(g2, "Rate per unit", "Rs " + BillCalculator.formatMoney(BillCalculator.RATE_PER_UNIT), x, right, y);
            y += 26;
            row(g2, "Energy charge", "Rs " + BillCalculator.formatMoney(reading.totalCost()), x, right, y);
            y += 18;
            dashed(g2, x, right, y);
            y += 30;
            g2.setFont(Ui.tracked(Fonts.condensed(12f), 0.12f));
            g2.setColor(Ui.MUTED);
            g2.drawString("TOTAL DUE", x, y);
            y += 38;
            g2.setFont(Fonts.condensedBold(40f));
            g2.setColor(Ui.INK);
            String total = "Rs " + BillCalculator.formatMoney(reading.totalCost());
            g2.drawString(total, x, y);
            int tw = g2.getFontMetrics().stringWidth(total);
            g2.setColor(Ui.SIGNAL);
            g2.fillRect(x, y + 6, Math.min(tw, right - x), 5);

            int by = h - 34;
            g2.setColor(Ui.INK);
            int bx = x;
            long seed = Double.doubleToLongBits(reading.units());
            while (bx < right) {
                int bw = 1 + (int) ((seed >>> (bx % 40)) & 3);
                g2.fillRect(bx, by, bw, 14);
                bx += bw + 2 + (int) ((seed >>> ((bx + 7) % 40)) & 1);
            }
            g2.dispose();
        }

        private static void row(Graphics2D g2, String label, String value, int x, int right, int y) {
            g2.setFont(Fonts.body(15f));
            g2.setColor(Ui.MUTED);
            g2.drawString(label, x, y);
            g2.setFont(Fonts.condensedBold(18f));
            g2.setColor(Ui.INK);
            g2.drawString(value, right - g2.getFontMetrics().stringWidth(value), y);
        }

        private static void dashed(Graphics2D g2, int x, int right, int y) {
            g2.setColor(Ui.LINE);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g2.drawLine(x, y, right, y);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    /** Bars for the last few monthly readings, newest in yellow. */
    static final class HistoryChart extends JComponent {

        List<BillDao.MonthlyReading> readings = List.of();

        HistoryChart() {
            setPreferredSize(new Dimension(600, 170));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int w = getWidth();
            int h = getHeight();
            int baseline = h - 26;
            int top = 22;
            g2.setColor(Ui.LINE);
            for (int i = 0; i <= 3; i++) {
                int y = top + (baseline - top) * i / 3;
                g2.drawLine(0, y, w, y);
            }
            if (readings.isEmpty()) {
                g2.setFont(Fonts.body(15f));
                g2.setColor(Ui.MUTED);
                String msg = "No readings saved yet.";
                g2.drawString(msg, (w - g2.getFontMetrics().stringWidth(msg)) / 2, (top + baseline) / 2);
                g2.dispose();
                return;
            }
            double max = 0;
            for (BillDao.MonthlyReading r : readings) {
                max = Math.max(max, r.units());
            }
            max = max <= 0 ? 1 : max * 1.1;
            int slots = Math.max(6, readings.size());
            int slot = w / slots;
            int barW = Math.min(64, (int) (slot * 0.5));
            int offset = (slots - readings.size()) * slot;
            for (int i = 0; i < readings.size(); i++) {
                BillDao.MonthlyReading r = readings.get(i);
                boolean newest = i == readings.size() - 1;
                int bh = (int) Math.round((baseline - top) * r.units() / max);
                int x = offset + i * slot + (slot - barW) / 2;
                g2.setColor(newest ? Ui.SIGNAL : Ui.GRAPHITE);
                g2.fillRect(x, baseline - bh, barW, bh);
                if (newest) {
                    g2.setColor(Ui.GRAPHITE);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRect(x + 1, baseline - bh + 1, barW - 2, bh - 2);
                }
                g2.setFont(Fonts.condensedBold(15f));
                g2.setColor(Ui.INK);
                String v = BillCalculator.formatUnits(r.units());
                g2.drawString(v, x + (barW - g2.getFontMetrics().stringWidth(v)) / 2, baseline - bh - 6);
                g2.setFont(Ui.tracked(Fonts.condensed(12f), 0.12f));
                g2.setColor(newest ? Ui.INK : Ui.MUTED);
                String m = r.date().format(MONTH).toUpperCase(Locale.ROOT);
                g2.drawString(m, x + (barW - g2.getFontMetrics().stringWidth(m)) / 2, baseline + 20);
            }
            g2.setColor(Ui.GRAPHITE);
            g2.fillRect(0, baseline, w, 2);
            g2.dispose();
        }
    }
}
