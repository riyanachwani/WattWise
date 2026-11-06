import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Log in and sign up in one window. The left half shows a meter with the
 * WattWise tagline; the right half holds the two forms behind tabs.
 */
public class AuthWindow extends JFrame {

    static final String LOG_IN = "Log in";
    static final String SIGN_UP = "Sign up";

    private final CardLayout cards = new CardLayout();
    private final JPanel forms = Ui.clear();
    private final Tab loginTab = new Tab(LOG_IN);
    private final Tab signupTab = new Tab(SIGN_UP);

    final JTextField loginEmail = Ui.field();
    final JPasswordField loginPassword = Ui.passwordField();
    final JCheckBox remember = new JCheckBox("Remember my email on this computer");

    final JTextField signupName = Ui.field();
    final JTextField signupEmail = Ui.field();
    final JPasswordField signupPassword = Ui.passwordField();
    final JPasswordField signupConfirm = Ui.passwordField();

    private Ui.Button loginButton;
    private Ui.Button signupButton;

    public AuthWindow() {
        super("WattWise");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setIconImages(Ui.windowIcons());
        setSize(1120, 700);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(new MeterSide());
        root.add(buildFormSide());
        setContentPane(root);

        String saved = Settings.get().rememberedEmail();
        if (!saved.isEmpty()) {
            loginEmail.setText(saved);
            remember.setSelected(true);
        }
        showTab(LOG_IN);
    }

    /** Opens the log-in window and closes the window it came from. */
    public static AuthWindow open(Window from) {
        AuthWindow window = new AuthWindow();
        window.setVisible(true);
        if (from != null) {
            from.dispose();
        }
        return window;
    }

    void showTab(String name) {
        cards.show(forms, name);
        loginTab.active = LOG_IN.equals(name);
        signupTab.active = SIGN_UP.equals(name);
        loginTab.repaint();
        signupTab.repaint();
        getRootPane().setDefaultButton(LOG_IN.equals(name) ? loginButton : signupButton);
        SwingUtilities.invokeLater(() -> {
            if (LOG_IN.equals(name)) {
                (loginEmail.getText().isEmpty() ? loginEmail : loginPassword).requestFocusInWindow();
            } else {
                signupName.requestFocusInWindow();
            }
        });
    }

    private JComponent buildFormSide() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Ui.CONCRETE);
        side.setBorder(BorderFactory.createEmptyBorder(56, 64, 40, 64));

        JPanel tabs = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Ui.LINE);
                g.fillRect(0, getHeight() - 2, getWidth(), 2);
            }
        };
        tabs.setOpaque(false);
        tabs.add(loginTab);
        tabs.add(signupTab);
        tabs.setPreferredSize(new Dimension(10, 52));
        side.add(tabs, BorderLayout.NORTH);

        forms.setLayout(cards);
        forms.add(buildLogin(), LOG_IN);
        forms.add(buildSignup(), SIGN_UP);
        side.add(forms, BorderLayout.CENTER);
        return side;
    }

    private JComponent buildLogin() {
        JPanel form = Ui.column();
        form.setBorder(BorderFactory.createEmptyBorder(34, 0, 0, 0));
        form.add(Ui.left(Ui.label("Welcome back", Fonts.condensedBold(34f), Ui.INK)));
        form.add(Ui.left(Ui.label("Log in to read your meter and check this month's bill.", Fonts.body(15f), Ui.MUTED)));
        form.add(Ui.gap(30));
        form.add(Ui.labelled("Email", loginEmail));
        form.add(Ui.gap(20));
        form.add(Ui.labelled("Password", withReveal(loginPassword)));
        form.add(Ui.gap(16));
        styleCheck(remember);
        form.add(Ui.left(remember));
        form.add(Ui.gap(28));
        loginButton = new Ui.Button("Log in");
        loginButton.addActionListener(e -> logIn());
        form.add(Ui.left(loginButton));
        form.add(Ui.gap(18));
        Ui.Button toSignup = new Ui.Button("New here? Create an account", Ui.Button.Kind.QUIET);
        toSignup.addActionListener(e -> showTab(SIGN_UP));
        form.add(Ui.left(toSignup));
        return form;
    }

    private JComponent buildSignup() {
        JPanel form = Ui.column();
        form.setBorder(BorderFactory.createEmptyBorder(34, 0, 0, 0));
        form.add(Ui.left(Ui.label("Set up your meter desk", Fonts.condensedBold(34f), Ui.INK)));
        form.add(Ui.left(Ui.label("One account keeps your readings and appliances together.", Fonts.body(15f), Ui.MUTED)));
        form.add(Ui.gap(24));
        form.add(Ui.labelled("Name", signupName));
        form.add(Ui.gap(14));
        form.add(Ui.labelled("Email", signupEmail));
        form.add(Ui.gap(14));
        JPanel passwords = new JPanel(new GridLayout(1, 2, 24, 0));
        passwords.setOpaque(false);
        passwords.add(Ui.labelled("Password", withReveal(signupPassword)));
        passwords.add(Ui.labelled("Confirm password", withReveal(signupConfirm)));
        passwords.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        form.add(Ui.left(passwords));
        form.add(Ui.gap(6));
        form.add(Ui.left(Ui.label("At least " + Validation.MIN_PASSWORD_LENGTH + " characters.", Fonts.body(13f), Ui.MUTED)));
        form.add(Ui.gap(24));
        signupButton = new Ui.Button("Create account");
        signupButton.addActionListener(e -> signUp());
        form.add(Ui.left(signupButton));
        form.add(Ui.gap(18));
        Ui.Button toLogin = new Ui.Button("Already have an account? Log in", Ui.Button.Kind.QUIET);
        toLogin.addActionListener(e -> showTab(LOG_IN));
        form.add(Ui.left(toLogin));
        return form;
    }

    /** Puts a SHOW/HIDE switch at the right end of a password field. */
    private static JComponent withReveal(JPasswordField field) {
        char bullet = field.getEchoChar();
        JPanel box = new JPanel(new BorderLayout());
        box.setOpaque(false);
        box.add(field, BorderLayout.CENTER);
        Ui.Button toggle = new Ui.Button("Show", Ui.Button.Kind.QUIET);
        toggle.setFocusable(false);
        toggle.addActionListener(e -> {
            boolean hidden = field.getEchoChar() != 0;
            field.setEchoChar(hidden ? (char) 0 : bullet);
            toggle.setText(hidden ? "HIDE" : "SHOW");
        });
        box.add(toggle, BorderLayout.EAST);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return box;
    }

    private static void styleCheck(JCheckBox box) {
        box.setOpaque(false);
        box.setFont(Fonts.body(14f));
        box.setForeground(Ui.INK);
        box.setFocusPainted(false);
        box.setIcon(new CheckIcon(false));
        box.setSelectedIcon(new CheckIcon(true));
        box.setIconTextGap(10);
        box.setBorder(BorderFactory.createEmptyBorder());
    }

    void logIn() {
        String e = loginEmail.getText().trim();
        String p = new String(loginPassword.getPassword());
        if (Validation.isBlank(e) || p.isEmpty()) {
            Dialogs.warn(this, "Please enter your email and password.");
            return;
        }
        String error = Validation.email(e);
        if (error != null) {
            Dialogs.warn(this, error);
            return;
        }
        try {
            UserDao.User user = new UserDao().authenticate(e, p);
            if (user == null) {
                loginPassword.setText("");
                Dialogs.warn(this, "The email or password is incorrect.");
                return;
            }
            Settings.get().rememberEmail(user.email(), remember.isSelected());
            Session.start(user.email(), user.name());
            AppShell.open(this);
        } catch (SQLException ex) {
            Dialogs.databaseError(this, "log you in", ex);
        }
    }

    void signUp() {
        String n = signupName.getText().trim();
        String e = signupEmail.getText().trim();
        String p = new String(signupPassword.getPassword());
        String cp = new String(signupConfirm.getPassword());
        String error = Validation.firstError(
                Validation.name(n),
                Validation.email(e),
                Validation.password(p),
                Validation.passwordsMatch(p, cp));
        if (error != null) {
            Dialogs.warn(this, error);
            return;
        }
        try {
            if (!new UserDao().register(n, e, p)) {
                Dialogs.warn(this, "An account with this email already exists. Please log in instead.");
                return;
            }
            Dialogs.info(this, "Your account is ready. Please log in.");
            loginEmail.setText(UserDao.normalizeEmail(e));
            loginPassword.setText("");
            signupPassword.setText("");
            signupConfirm.setText("");
            showTab(LOG_IN);
        } catch (SQLException ex) {
            Dialogs.databaseError(this, "create your account", ex);
        }
    }

    /** A tab heading: bold condensed text with a yellow rule under the open one. */
    private final class Tab extends JComponent {

        private final String text;
        private boolean active;

        Tab(String text) {
            this.text = text;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showTab(text);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setFont(Ui.tracked(Fonts.condensedBold(20f), 0.10f));
            g2.setColor(active ? Ui.INK : Ui.MUTED);
            String label = text.toUpperCase();
            g2.drawString(label, 0, getHeight() - 18);
            if (active) {
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Ui.SIGNAL);
                g2.fillRect(0, getHeight() - 6, fm.stringWidth(label) + 24, 6);
            }
            g2.dispose();
        }
    }

    /** A square tick box drawn in the house style. */
    private static final class CheckIcon implements javax.swing.Icon {

        private final boolean on;

        CheckIcon(boolean on) {
            this.on = on;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setColor(on ? Ui.SIGNAL : Ui.PAPER);
            g2.fillRect(x, y, 18, 18);
            g2.setColor(Ui.GRAPHITE);
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.drawRect(x + 1, y + 1, 16, 16);
            if (on) {
                g2.setStroke(new java.awt.BasicStroke(2.6f));
                g2.drawPolyline(new int[]{x + 4, x + 8, x + 14}, new int[]{y + 9, y + 13, y + 5}, 3);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }

    /** The left half: a graphite panel with a drawn meter and the tagline. */
    private static final class MeterSide extends JPanel {

        private final SegmentDisplay readout = new SegmentDisplay(6, 58);

        MeterSide() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(44, 52, 0, 52));
            setBackground(Ui.GRAPHITE);

            JPanel brand = Ui.row();
            brand.add(Ui.boltMark(44));
            brand.add(Ui.gap(14));
            brand.add(Ui.label("WATTWISE", Ui.tracked(Fonts.condensedBold(32f), 0.06f), Ui.ON_GRAPHITE));
            add(brand, BorderLayout.NORTH);

            JPanel middle = Ui.column();
            middle.add(Ui.vglue());
            middle.add(Ui.left(Ui.caption("Single phase energy meter  ·  WW-01", Ui.ON_GRAPHITE_MUTED)));
            middle.add(Ui.gap(10));
            readout.setValue("01248.6");
            middle.add(Ui.withUnit(readout, "kWh", Ui.SIGNAL));
            middle.add(Ui.gap(34));
            middle.add(Ui.left(Ui.label("SHINE BRIGHT,", Fonts.condensedBold(58f), Ui.ON_GRAPHITE)));
            middle.add(Ui.left(Ui.label("SAVE RIGHT.", Fonts.condensedBold(58f), Ui.SIGNAL)));
            middle.add(Ui.gap(16));
            middle.add(Ui.paragraph("Read your meter, see the bill before it arrives, "
                    + "and find out which appliances are behind it.", Fonts.body(17f), Ui.ON_GRAPHITE_MUTED));
            middle.add(Ui.vglue());
            add(middle, BorderLayout.CENTER);

            JPanel foot = Ui.column();
            foot.add(Ui.left(new Ticks()));
            foot.add(Ui.gap(18));
            foot.add(Ui.left(Ui.hazardStrip(14)));
            add(foot, BorderLayout.SOUTH);
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "none");
        }
    }

    /** A row of the meter's specification marks along the bottom. */
    private static final class Ticks extends JComponent {

        Ticks() {
            setPreferredSize(new Dimension(460, 34));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setFont(Ui.tracked(Fonts.condensed(12f), 0.12f));
            String[] marks = {"230 V", "5-30 A", "50 Hz", "3200 IMP/kWh", "CLASS 1.0"};
            int x = 0;
            for (String m : marks) {
                g2.setColor(Ui.GRAPHITE_LINE);
                g2.fillRect(x, 0, 2, 12);
                g2.setColor(Ui.ON_GRAPHITE_MUTED);
                g2.drawString(m, x, 30);
                x += g2.getFontMetrics().stringWidth(m) + 28;
            }
            g2.setColor(new Color(0xE0412A));
            g2.fillOval(getWidth() - 14, 2, 10, 10);
            g2.dispose();
        }
    }
}
