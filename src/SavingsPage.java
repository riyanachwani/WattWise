import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Savings planner: set the bill you'd like, see how far the current bill is
 * from it on a dial, and get a list of appliances to run for less time.
 */
public class SavingsPage extends Page {

    final JTextField target = Ui.field();
    private final Gauge gauge = new Gauge();
    private final JLabel summary = Ui.label("", Fonts.condensedBold(24f), Ui.INK);
    private final JLabel detail = Ui.label("", Fonts.body(15f), Ui.MUTED);
    private final JPanel steps = Ui.column();
    BillDao.Reading reading;
    List<ApplianceDao.Appliance> appliances = List.of();
    SavingsPlanner.Plan plan;

    public SavingsPage() {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.4;
        c.insets = new Insets(0, 0, 0, 16);
        add(sized(buildDial(), 380), c);
        c.weightx = 0.6;
        c.insets = new Insets(0, 0, 0, 0);
        add(sized(buildPlan(), 540), c);
    }

    @Override
    public String navLabel() {
        return "Savings planner";
    }

    @Override
    public String title() {
        return "Savings planner";
    }

    @Override
    public String subtitle() {
        return "Pick the bill you want and get a plan for which appliances to run less.";
    }

    private static JComponent sized(JComponent c, int width) {
        c.setPreferredSize(new Dimension(width, 400));
        c.setMinimumSize(new Dimension(width - 80, 300));
        return c;
    }

    private JComponent buildDial() {
        JPanel sheet = Ui.sheet("dial");
        sheet.setLayout(new BorderLayout());
        sheet.add(Ui.sheetHeader("This month against your target", null), BorderLayout.NORTH);
        sheet.add(gauge, BorderLayout.CENTER);

        JPanel input = Ui.column();
        input.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        input.add(Ui.labelled("Bill you'd like (Rs)", target));
        input.add(Ui.gap(16));
        Ui.Button build = new Ui.Button("Build my plan");
        build.addActionListener(e -> buildPlanFromInput());
        target.addActionListener(e -> buildPlanFromInput());
        input.add(Ui.left(build));
        sheet.add(input, BorderLayout.SOUTH);
        return sheet;
    }

    private JComponent buildPlan() {
        JPanel sheet = Ui.sheet("plan");
        sheet.setLayout(new BorderLayout());
        JPanel head = Ui.column();
        head.add(Ui.left(Ui.sheetHeader("Cut-back plan", null)));
        head.add(Ui.left(summary));
        head.add(Ui.gap(4));
        head.add(Ui.left(detail));
        head.add(Ui.gap(16));
        sheet.add(head, BorderLayout.NORTH);
        sheet.add(Ui.scroller(steps), BorderLayout.CENTER);
        return sheet;
    }

    @Override
    public void refresh() {
        if (!Session.isLoggedIn()) {
            return;
        }
        try {
            load(new BillDao().latest(Session.email()), new ApplianceDao().list(Session.email()));
        } catch (SQLException e) {
            Dialogs.databaseError(this, "load your bill and appliances", e);
        }
    }

    void load(BillDao.Reading latest, List<ApplianceDao.Appliance> list) {
        reading = latest;
        appliances = list;
        gauge.current = latest == null ? 0 : latest.totalCost();
        Double wanted = Validation.parseNumber(target.getText());
        if (latest != null && wanted != null && Validation.amount(target.getText()) == null) {
            makePlan(wanted);
        } else {
            plan = null;
            gauge.target = -1;
            render();
        }
    }

    void buildPlanFromInput() {
        if (reading == null) {
            Dialogs.warn(this, "Read your meter on the Meter page first, so the plan knows your current bill.");
            return;
        }
        String error = Validation.amount(target.getText());
        if (error != null) {
            Dialogs.warn(this, error);
            return;
        }
        makePlan(Validation.parseNumber(target.getText()));
    }

    private void makePlan(double wantedBill) {
        gauge.target = wantedBill;
        double unitsToSave = BillCalculator.unitsToSave(reading.units(), wantedBill);
        plan = SavingsPlanner.plan(appliances, unitsToSave);
        render();
    }

    private void render() {
        gauge.repaint();
        steps.removeAll();
        if (reading == null) {
            summary.setText("No meter reading yet");
            detail.setText("Read your meter on the Meter page, then come back to plan.");
        } else if (plan == null) {
            summary.setText("Current bill  Rs " + BillCalculator.formatMoney(reading.totalCost()));
            detail.setText("Type the bill you'd like and press Build my plan.");
        } else if (plan.unitsNeeded() <= 0) {
            summary.setText("You're already under target");
            detail.setText("This month's bill is at or below Rs " + BillCalculator.formatMoney(gauge.target) + ". Nothing to cut.");
        } else if (appliances.isEmpty()) {
            summary.setText("Cut " + BillCalculator.formatUnits(plan.unitsNeeded()) + " kWh a month");
            detail.setText("Add your appliances on the Appliances page so the plan can say which to run less.");
        } else {
            summary.setText("Cut " + BillCalculator.formatUnits(plan.unitsNeeded()) + " kWh to reach Rs "
                    + BillCalculator.formatMoney(gauge.target));
            detail.setText(plan.reachesTarget()
                    ? "These changes get you there, saving about Rs "
                    + BillCalculator.formatMoney(BillCalculator.costFor(plan.unitsSaved())) + " a month."
                    : "Cutting each appliance by up to half still leaves "
                    + BillCalculator.formatUnits(plan.shortfall()) + " kWh to find.");
            int n = 1;
            for (SavingsPlanner.Step s : plan.steps()) {
                steps.add(stepRow(n++, s));
            }
            if (!plan.reachesTarget()) {
                steps.add(Ui.gap(14));
                steps.add(shortfallNote());
            }
        }
        steps.revalidate();
        steps.repaint();
    }

    private JComponent stepRow(int n, SavingsPlanner.Step s) {
        JPanel row = Ui.clear();
        row.setLayout(new GridBagLayout());
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE),
                BorderFactory.createEmptyBorder(10, 0, 10, 0)));
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        JLabel num = Ui.label(String.format("%02d", n), Fonts.condensedBold(22f), Ui.SIGNAL_DEEP);
        fix(num, 44);
        row.add(num, c);
        JPanel text = Ui.column();
        text.add(Ui.left(Ui.label(s.appliance(), Fonts.bodySemibold(16f), Ui.INK)));
        text.add(Ui.left(Ui.label("Run " + BillCalculator.formatUnits(s.newHours()) + " h a day, was "
                + BillCalculator.formatUnits(s.currentHours()) + " h", Fonts.body(14f), Ui.MUTED)));
        text.setMinimumSize(new Dimension(120, text.getPreferredSize().height));
        text.setPreferredSize(new Dimension(160, text.getPreferredSize().height));
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        row.add(text, c);
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel cut = Ui.label("-" + BillCalculator.formatUnits(s.hoursCut()) + " h", Fonts.condensedBold(18f), Ui.INK);
        cut.setHorizontalAlignment(SwingConstants.RIGHT);
        fix(cut, 70);
        row.add(cut, c);
        JLabel units = Ui.label("-" + BillCalculator.formatUnits(s.unitsSaved()) + " kWh", Fonts.condensedBold(18f), Ui.INK);
        units.setHorizontalAlignment(SwingConstants.RIGHT);
        fix(units, 100);
        row.add(units, c);
        JLabel money = Ui.label("Rs " + BillCalculator.formatMoney(s.moneySaved()), Fonts.condensedBold(18f), Ui.GOOD);
        money.setHorizontalAlignment(SwingConstants.RIGHT);
        fix(money, 110);
        row.add(money, c);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static void fix(JComponent c, int width) {
        Dimension d = new Dimension(width, 28);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
    }

    private JComponent shortfallNote() {
        JPanel note = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                g2.setColor(new Color(0xFFF4C7));
                g2.fillRect(0, 0, getWidth(), getHeight());
                Ui.hazard(g2, 0, 0, 10, getHeight(), 6);
                g2.dispose();
            }
        };
        note.setOpaque(false);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setBorder(BorderFactory.createEmptyBorder(12, 26, 12, 16));
        note.add(Ui.paragraph("The rest has to come from always-on appliances, newer efficient models, "
                + "or a higher target. The fridge and Wi-Fi router are left out of the plan on purpose.",
                Fonts.body(14f), Ui.INK), BorderLayout.CENTER);
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        return note;
    }

    /** A half-circle dial: the needle is this month's bill, the notch is the target. */
    static final class Gauge extends JComponent {

        double current;
        double target = -1;

        Gauge() {
            setPreferredSize(new Dimension(360, 260));
        }

        double scaleMax() {
            double max = Math.max(current, target) * 1.25;
            if (max <= 0) {
                return 1000;
            }
            double step = Math.pow(10, Math.floor(Math.log10(max)));
            return Math.ceil(max / step) * step;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int w = getWidth();
            int h = getHeight();
            int r = Math.max(60, Math.min(w / 2 - 34, h - 150));
            int cx = w / 2;
            int cy = Math.max(26 + r, (h - (r + 120)) / 2 + r + 20);
            double max = scaleMax();
            int thick = 26;

            g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
            g2.setColor(Ui.CONCRETE);
            g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 0, 180, Arc2D.OPEN));
            if (target >= 0) {
                double t = Math.min(1, target / max);
                g2.setColor(new Color(0xCFE3C0));
                g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 180, -180 * t, Arc2D.OPEN));
            }
            double v = Math.min(1, current / max);
            g2.setColor(target >= 0 && current > target ? Ui.SIGNAL : Ui.GRAPHITE);
            g2.setStroke(new BasicStroke(10, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
            g2.draw(new Arc2D.Double(cx - r - 14, cy - r - 14, (r + 14) * 2, (r + 14) * 2, 180, -180 * v, Arc2D.OPEN));

            g2.setStroke(new BasicStroke(2f));
            g2.setFont(Fonts.condensed(12f));
            for (int i = 0; i <= 10; i++) {
                double a = Math.PI * (1 - i / 10.0);
                double inner = r - thick / 2.0 - (i % 5 == 0 ? 14 : 7);
                double outer = r - thick / 2.0 - 2;
                g2.setColor(Ui.MUTED);
                g2.draw(new Line2D.Double(cx + Math.cos(a) * inner, cy - Math.sin(a) * inner,
                        cx + Math.cos(a) * outer, cy - Math.sin(a) * outer));
                if (i % 5 == 0) {
                    String label = BillCalculator.formatUnits(max * i / 10);
                    double lr = inner - 14;
                    int tx = (int) (cx + Math.cos(a) * lr) - g2.getFontMetrics().stringWidth(label) / 2;
                    int ty = (int) (cy - Math.sin(a) * lr) + 5;
                    g2.drawString(label, tx, ty);
                }
            }
            if (target >= 0) {
                double a = Math.PI * (1 - Math.min(1, target / max));
                g2.setColor(Ui.GOOD);
                g2.setStroke(new BasicStroke(4f));
                double r1 = r - thick / 2.0 - 4;
                double r2 = r + thick / 2.0 + 4;
                g2.draw(new Line2D.Double(cx + Math.cos(a) * r1, cy - Math.sin(a) * r1,
                        cx + Math.cos(a) * r2, cy - Math.sin(a) * r2));
            }
            double na = Math.PI * (1 - v);
            g2.setColor(Ui.GRAPHITE);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double nl = r - thick - 10;
            g2.draw(new Line2D.Double(cx, cy, cx + Math.cos(na) * nl, cy - Math.sin(na) * nl));
            g2.fillOval(cx - 9, cy - 9, 18, 18);
            g2.setColor(Ui.SIGNAL);
            g2.fillOval(cx - 4, cy - 4, 8, 8);

            int y = cy + 34;
            g2.setFont(Ui.tracked(Fonts.condensed(12f), 0.12f));
            g2.setColor(Ui.MUTED);
            centre(g2, "THIS MONTH", cx - r / 2, y);
            centre(g2, "TARGET", cx + r / 2, y);
            g2.setFont(Fonts.condensedBold(26f));
            g2.setColor(Ui.INK);
            centre(g2, current > 0 ? "Rs " + BillCalculator.formatMoney(current) : "-", cx - r / 2, y + 28);
            g2.setColor(target >= 0 ? Ui.GOOD : Ui.MUTED);
            centre(g2, target >= 0 ? "Rs " + BillCalculator.formatMoney(target) : "-", cx + r / 2, y + 28);
            if (target >= 0 && current > 0) {
                double gap = current - target;
                g2.setFont(Fonts.body(14f));
                g2.setColor(Ui.MUTED);
                centre(g2, gap > 0 ? "Rs " + BillCalculator.formatMoney(gap) + " over target"
                        : "Rs " + BillCalculator.formatMoney(-gap) + " under target", cx, y + 56);
            }
            g2.dispose();
        }

        private static void centre(Graphics2D g2, String s, int x, int y) {
            g2.drawString(s, x - g2.getFontMetrics().stringWidth(s) / 2, y);
        }
    }
}
