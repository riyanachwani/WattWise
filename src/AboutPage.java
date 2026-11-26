import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * What WattWise is for, and how it works out the numbers.
 */
public class AboutPage extends Page {

    public AboutPage() {
        setLayout(new BorderLayout(0, 16));

        JPanel mission = new JPanel(new BorderLayout(28, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                g2.setColor(Ui.GRAPHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                Ui.hazard(g2, 0, getHeight() - 10, getWidth(), 10, 10);
                g2.dispose();
            }
        };
        mission.setOpaque(false);
        mission.setBorder(BorderFactory.createEmptyBorder(30, 34, 40, 34));
        JPanel words = Ui.column();
        words.add(Ui.left(Ui.caption("Why WattWise", Ui.SIGNAL)));
        words.add(Ui.gap(10));
        words.add(Ui.left(Ui.label("Energy-conscious living, one meter reading at a time.",
                Fonts.condensedBold(32f), Ui.ON_GRAPHITE)));
        words.add(Ui.gap(12));
        words.add(Ui.paragraph("WattWise is your go-to desk for energy-conscious living. "
                + "It helps households understand their electricity use, see what each appliance costs, "
                + "and make small changes that add up to a lower bill and a more sustainable home.",
                Fonts.body(16f), Ui.ON_GRAPHITE_MUTED));
        mission.add(words, BorderLayout.CENTER);
        add(mission, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);
        lower.add(howItWorks());
        lower.add(quickWins());
        JPanel lowerHolder = Ui.clear();
        lowerHolder.setLayout(new BorderLayout());
        lowerHolder.add(lower, BorderLayout.NORTH);
        add(lowerHolder, BorderLayout.CENTER);
    }

    @Override
    public String navLabel() {
        return "About";
    }

    @Override
    public String title() {
        return "About WattWise";
    }

    @Override
    public String subtitle() {
        return "What the app does, and how it works out the numbers.";
    }

    private JComponent howItWorks() {
        JPanel sheet = Ui.sheet("how");
        sheet.setLayout(new BorderLayout());
        sheet.add(Ui.sheetHeader("How the numbers work", null), BorderLayout.NORTH);
        JPanel list = Ui.column();
        String[][] items = {
            {"Bill", "Units on your meter × Rs " + BillCalculator.formatMoney(BillCalculator.RATE_PER_UNIT) + " per kWh."},
            {"Appliance use", "Watts × hours a day × 30 days ÷ 1000 = kWh a month."},
            {"Unaccounted", "Meter units minus what your appliance list adds up to."},
            {"Savings plan", "Trims the biggest loads first, never by more than half their hours, "
                + "and leaves always-on appliances like the fridge alone."},
            {"History", "Each month keeps its latest reading, so the chart shows one bar per month."},
        };
        for (String[] item : items) {
            JPanel row = Ui.column();
            row.add(Ui.left(Ui.label(item[0].toUpperCase(), Ui.tracked(Fonts.condensedBold(15f), 0.08f), Ui.INK)));
            row.add(Ui.paragraph(item[1], Fonts.body(15f), Ui.MUTED));
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
            list.add(Ui.left(row));
        }
        sheet.add(list, BorderLayout.CENTER);
        return sheet;
    }

    private JComponent quickWins() {
        JPanel sheet = Ui.sheet("tips");
        sheet.setLayout(new BorderLayout());
        sheet.add(Ui.sheetHeader("Quick wins", null), BorderLayout.NORTH);
        JPanel list = Ui.column();
        String[] tips = {
            "Set the air conditioner to 24°C or warmer.",
            "Switch the water heater off once the water is hot.",
            "Swap old tube lights and bulbs for LEDs.",
            "Turn the TV and computer off at the wall, not on standby.",
        };
        for (String tip : tips) {
            JPanel row = Ui.row();
            row.add(Ui.label("›", Fonts.condensedBold(20f), Ui.SIGNAL_DEEP));
            row.add(Ui.gap(10));
            row.add(Ui.label(tip, Fonts.body(15f), Ui.INK));
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
            list.add(Ui.left(row));
        }
        sheet.add(list, BorderLayout.CENTER);
        return sheet;
    }
}
