import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * The main WattWise window: a graphite rail on the left like the side of a
 * meter cabinet, a header with the page title and the tariff, and the
 * current page below.
 */
public class AppShell extends JFrame {

    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final List<NavItem> navItems = new ArrayList<>();
    private final CardLayout cards = new CardLayout();
    private final JPanel deck = Ui.clear();
    private final JPanel nav = Ui.column();
    private final JLabel title = Ui.label("", Fonts.condensedBold(38f), Ui.INK);
    private final JLabel subtitle = Ui.label("", Fonts.body(15f), Ui.MUTED);
    private Page current;

    public AppShell(List<Page> pageList) {
        super("WattWise");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setIconImages(Ui.windowIcons());
        setMinimumSize(new Dimension(1120, 740));
        setSize(1240, 800);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CONCRETE);
        root.add(buildRail(), BorderLayout.WEST);

        JPanel main = Ui.clear();
        main.setLayout(new BorderLayout());
        main.setBorder(BorderFactory.createEmptyBorder(24, 34, 26, 34));
        main.add(buildHeader(), BorderLayout.NORTH);
        deck.setLayout(cards);
        main.add(deck, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        int number = 1;
        for (Page page : pageList) {
            addPage(page, number++);
        }
        if (!pageList.isEmpty()) {
            showPage(pageList.get(0));
        }
    }

    /** Opens the main window for the logged-in user and closes the window it came from. */
    public static AppShell open(Window from) {
        AppShell shell = new AppShell(List.of(
                new MeterPage(),
                new AppliancesPage(),
                new SavingsPage(),
                new AboutPage(),
                new ContactPage()));
        shell.setVisible(true);
        if (from != null) {
            from.dispose();
        }
        return shell;
    }

    private void addPage(Page page, int number) {
        page.attach(this);
        pages.put(page.navLabel(), page);
        deck.add(page, page.navLabel());
        NavItem item = new NavItem(String.format("%02d", number), page);
        navItems.add(item);
        nav.add(item);
    }

    /** Switches to the page with the given rail label, like "Meter". */
    public void showPage(String navLabel) {
        Page page = pages.get(navLabel);
        if (page != null) {
            showPage(page);
        }
    }

    private void showPage(Page page) {
        current = page;
        title.setText(page.title().toUpperCase(Locale.ROOT));
        subtitle.setText(page.subtitle());
        cards.show(deck, page.navLabel());
        for (NavItem item : navItems) {
            item.repaint();
        }
        page.refresh();
    }

    /** Reloads every page, for example after the meter reading changes. */
    public void refreshAll() {
        for (Page page : pages.values()) {
            if (page != current) {
                page.refresh();
            }
        }
        if (current != null) {
            current.refresh();
        }
    }

    private JComponent buildRail() {
        JPanel rail = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Ui.GRAPHITE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Ui.GRAPHITE_LINE);
                g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        rail.setPreferredSize(new Dimension(248, 10));

        JPanel top = Ui.column();
        top.setBorder(BorderFactory.createEmptyBorder(26, 24, 0, 24));
        JPanel brand = Ui.row();
        brand.add(Ui.boltMark(38));
        brand.add(Ui.gap(12));
        JPanel words = Ui.column();
        words.add(Ui.left(Ui.label("WATTWISE", Ui.tracked(Fonts.condensedBold(26f), 0.06f), Ui.ON_GRAPHITE)));
        words.add(Ui.left(Ui.caption("Home energy desk", Ui.ON_GRAPHITE_MUTED)));
        brand.add(words);
        top.add(Ui.left(brand));
        top.add(Ui.gap(22));
        JComponent tape = Ui.hazardStrip(8);
        top.add(Ui.left(tape));
        top.add(Ui.gap(26));
        top.add(Ui.left(Ui.caption("Panels", Ui.ON_GRAPHITE_MUTED)));
        top.add(Ui.gap(8));
        rail.add(top, BorderLayout.NORTH);

        JPanel navWrap = Ui.clear();
        navWrap.setLayout(new BorderLayout());
        navWrap.add(nav, BorderLayout.NORTH);
        rail.add(navWrap, BorderLayout.CENTER);

        JPanel bottom = Ui.column();
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 24, 26, 24));
        bottom.add(Ui.left(Ui.caption("Signed in", Ui.ON_GRAPHITE_MUTED)));
        bottom.add(Ui.gap(4));
        String name = Session.isLoggedIn() ? Session.name() : "";
        String email = Session.isLoggedIn() ? Session.email() : "";
        bottom.add(Ui.left(Ui.label(name, Fonts.bodySemibold(16f), Ui.ON_GRAPHITE)));
        bottom.add(Ui.left(Ui.label(email, Fonts.body(13f), Ui.ON_GRAPHITE_MUTED)));
        bottom.add(Ui.gap(16));
        Ui.Button logout = new Ui.Button("Log out", Ui.Button.Kind.OUTLINE_ON_DARK);
        logout.addActionListener(e -> logOut());
        bottom.add(Ui.left(logout));
        rail.add(bottom, BorderLayout.SOUTH);
        return rail;
    }

    private JComponent buildHeader() {
        JPanel header = Ui.clear();
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JPanel text = Ui.column();
        text.add(Ui.left(title));
        text.add(Ui.left(subtitle));
        header.add(text, BorderLayout.WEST);

        JPanel right = Ui.column();
        right.add(Ui.vglue());
        right.add(new TariffChip());
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void logOut() {
        if (!Dialogs.confirm(this, "Log out of WattWise?")) {
            return;
        }
        Session.end();
        AuthWindow.open(this);
    }

    /** Shows the tariff the bills are worked out with, in a small LCD window. */
    private static final class TariffChip extends JComponent {

        private final String month = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)).toUpperCase(Locale.ROOT);

        TariffChip() {
            setPreferredSize(new Dimension(250, 58));
            setMaximumSize(new Dimension(250, 58));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Ui.GRAPHITE);
            g2.fillRect(0, 0, w, h);
            g2.setColor(Ui.LCD);
            g2.fillRect(6, 6, 128, h - 12);
            g2.setColor(Ui.LCD_INK);
            g2.setFont(Ui.tracked(Fonts.condensed(10.5f), 0.12f));
            g2.drawString("TARIFF", 13, 21);
            g2.setFont(Fonts.condensedBold(20f));
            g2.drawString("Rs " + BillCalculator.formatMoney(BillCalculator.RATE_PER_UNIT), 13, 42);
            FontMetrics fm = g2.getFontMetrics();
            int after = 13 + fm.stringWidth("Rs " + BillCalculator.formatMoney(BillCalculator.RATE_PER_UNIT)) + 4;
            g2.setFont(Fonts.condensed(13f));
            g2.drawString("/kWh", after, 42);
            g2.setColor(Ui.ON_GRAPHITE_MUTED);
            g2.setFont(Ui.tracked(Fonts.condensed(10.5f), 0.12f));
            g2.drawString("BILLING MONTH", 146, 21);
            g2.setColor(Ui.SIGNAL);
            g2.setFont(Fonts.condensedBold(20f));
            g2.drawString(month, 146, 42);
            g2.dispose();
        }
    }

    /** One entry in the side rail. The open page gets a yellow bar. */
    private final class NavItem extends JComponent {

        private final String number;
        private final Page page;
        private boolean hover;

        NavItem(String number, Page page) {
            this.number = number;
            this.page = page;
            setPreferredSize(new Dimension(248, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    SwingUtilities.invokeLater(() -> showPage(page));
                }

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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            boolean active = page == current;
            int h = getHeight();
            if (active) {
                g2.setColor(Ui.GRAPHITE_RAISED);
                g2.fillRect(0, 0, getWidth() - 1, h);
                g2.setColor(Ui.SIGNAL);
                g2.fillRect(0, 0, 5, h);
            } else if (hover) {
                g2.setColor(new Color(0x1C2024));
                g2.fillRect(0, 0, getWidth() - 1, h);
            }
            g2.setFont(Fonts.condensed(14f));
            g2.setColor(active ? Ui.SIGNAL : Ui.ON_GRAPHITE_MUTED);
            int base = h / 2 + 6;
            g2.drawString(number, 24, base);
            g2.setFont(Ui.tracked(Fonts.condensedBold(19f), 0.06f));
            g2.setColor(active || hover ? Ui.ON_GRAPHITE : Ui.ON_GRAPHITE_MUTED);
            g2.drawString(page.navLabel().toUpperCase(Locale.ROOT), 56, base + 1);
            g2.dispose();
        }
    }
}
