import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * How to reach the WattWise team, with a button to copy each address or
 * number.
 */
public class ContactPage extends Page {

    public ContactPage() {
        setLayout(new BorderLayout(0, 16));

        JPanel intro = Ui.sheet("intro");
        intro.setLayout(new BorderLayout());
        intro.add(Ui.paragraph("Questions about your bill, an idea for the app, or something "
                + "that doesn't look right? Write to us or call, and one of the founders will get back to you.",
                Fonts.body(16f), Ui.INK), BorderLayout.CENTER);
        add(intro, BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1, 2, 16, 0));
        cols.setOpaque(false);
        cols.add(card("Email us", new String[][]{
            {"Premveer Yadav", "premveer770@gmail.com"},
            {"Riya Nachwani", "riyanachwani22@gmail.com"}}));
        cols.add(card("Call us", new String[][]{
            {"Premveer Yadav", "9340135658"},
            {"Riya Nachwani", "9977712461"}}));
        JPanel holder = Ui.clear();
        holder.setLayout(new BorderLayout(0, 16));
        holder.add(cols, BorderLayout.NORTH);
        JPanel faqHolder = Ui.clear();
        faqHolder.setLayout(new BorderLayout());
        faqHolder.add(faq(), BorderLayout.NORTH);
        holder.add(faqHolder, BorderLayout.CENTER);
        add(holder, BorderLayout.CENTER);
    }

    @Override
    public String navLabel() {
        return "Contact";
    }

    @Override
    public String title() {
        return "Get in touch";
    }

    @Override
    public String subtitle() {
        return "Reach the WattWise team by email or phone.";
    }

    private JComponent faq() {
        JPanel sheet = Ui.sheet("faq");
        sheet.setLayout(new BorderLayout());
        sheet.add(Ui.sheetHeader("Before you write", null), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(1, 3, 28, 0));
        grid.setOpaque(false);
        String[][] items = {
            {"Why is my real bill different?",
                "WattWise uses a flat Rs " + BillCalculator.formatMoney(BillCalculator.RATE_PER_UNIT)
                + " per unit. Your electricity board may add slab rates, fixed charges and taxes."},
            {"What are unaccounted units?",
                "Units your meter counted that your appliance list doesn't explain. Add the missing "
                + "appliances or check the hours you entered."},
            {"Is my password safe?",
                "Passwords are stored as salted hashes, never as plain text, so nobody can read them "
                + "from the database."},
        };
        for (String[] item : items) {
            JPanel box = Ui.column();
            box.add(Ui.left(Ui.label(item[0], Fonts.condensedBold(18f), Ui.INK)));
            box.add(Ui.gap(6));
            box.add(Ui.paragraph(item[1], Fonts.body(14f), Ui.MUTED));
            JPanel top = Ui.clear();
            top.setLayout(new BorderLayout());
            top.add(box, BorderLayout.NORTH);
            grid.add(top);
        }
        sheet.add(grid, BorderLayout.CENTER);
        return sheet;
    }

    private JComponent card(String caption, String[][] entries) {
        JPanel sheet = Ui.sheet("card");
        sheet.setLayout(new BorderLayout());
        sheet.add(Ui.sheetHeader(caption, null), BorderLayout.NORTH);
        JPanel list = Ui.column();
        for (String[] e : entries) {
            list.add(entry(e[0], e[1]));
        }
        sheet.add(list, BorderLayout.CENTER);
        return sheet;
    }

    private JComponent entry(String who, String value) {
        JPanel row = Ui.clear();
        row.setLayout(new BorderLayout(12, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE),
                BorderFactory.createEmptyBorder(12, 0, 12, 0)));
        JPanel text = Ui.column();
        text.add(Ui.left(Ui.caption(who, Ui.MUTED)));
        text.add(Ui.left(Ui.label(value, Fonts.condensedBold(22f), Ui.INK)));
        row.add(text, BorderLayout.CENTER);
        Ui.Button copy = new Ui.Button("Copy", Ui.Button.Kind.OUTLINE);
        copy.setPreferredSize(new Dimension(96, 40));
        copy.addActionListener(ev -> {
            copy(value);
            copy.setText("COPIED");
            Timer reset = new Timer(1600, t -> copy.setText("COPY"));
            reset.setRepeats(false);
            reset.start();
        });
        JPanel right = Ui.clear();
        right.setLayout(new java.awt.GridBagLayout());
        right.add(copy);
        row.add(right, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    /** Puts text on the system clipboard. */
    static void copy(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
    }
}
