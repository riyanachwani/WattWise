import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;

/**
 * The load list: every appliance with its wattage and daily hours, and what
 * it adds to the month in units and rupees, biggest first.
 */
public class AppliancesPage extends Page {

    private static final String PICK = "Pick a typical appliance…";
    private static final int[] WIDTHS = {0, 80, 80, 104, 116, 170, 86};

    final JComboBox<Object> preset = new JComboBox<>();
    final JTextField name = Ui.field();
    final JTextField watts = Ui.field();
    final JTextField hours = Ui.field();
    private final JPanel rows = Ui.column();
    private final JLabel totals = Ui.label("", Fonts.condensedBold(17f), Ui.INK);
    List<ApplianceDao.Appliance> appliances = new ArrayList<>();

    public AppliancesPage() {
        setLayout(new BorderLayout(0, 16));
        add(buildForm(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    @Override
    public String navLabel() {
        return "Appliances";
    }

    @Override
    public String title() {
        return "Appliance load";
    }

    @Override
    public String subtitle() {
        return "What each appliance adds to your month, worked out from its watts and daily hours.";
    }

    private JComponent buildForm() {
        JPanel sheet = Ui.sheet("add");
        sheet.setLayout(new BorderLayout());
        sheet.add(Ui.sheetHeader("Add an appliance", Ui.caption("Typical wattages fill in for you", Ui.MUTED)), BorderLayout.NORTH);

        preset.addItem(PICK);
        for (ApplianceCatalog.Preset p : ApplianceCatalog.presets()) {
            preset.addItem(p);
        }
        styleCombo(preset);
        preset.addActionListener(e -> {
            if (preset.getSelectedItem() instanceof ApplianceCatalog.Preset p) {
                name.setText(p.name());
                watts.setText(BillCalculator.formatUnits(p.watts()));
                hours.requestFocusInWindow();
            }
        });
        name.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (watts.getText().isBlank() && !name.getText().isBlank()) {
                    watts.setText(BillCalculator.formatUnits(ApplianceCatalog.guessWatts(name.getText())));
                }
            }
        });

        JPanel fields = Ui.clear();
        fields.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.SOUTHWEST;
        c.insets = new Insets(0, 0, 0, 22);
        c.weightx = 0.32;
        fields.add(Ui.labelled("Typical appliance", preset), c);
        c.weightx = 0.32;
        fields.add(Ui.labelled("Name", name), c);
        c.weightx = 0.12;
        fields.add(Ui.labelled("Watts", watts), c);
        c.weightx = 0.12;
        fields.add(Ui.labelled("Hours a day", hours), c);
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        Ui.Button add = new Ui.Button("Add to load");
        add.addActionListener(e -> addAppliance());
        hours.addActionListener(e -> addAppliance());
        fields.add(add, c);
        sheet.add(fields, BorderLayout.CENTER);
        return sheet;
    }

    private JComponent buildTable() {
        JPanel sheet = Ui.sheet("load");
        sheet.setLayout(new BorderLayout());
        JPanel right = Ui.row();
        right.add(totals);
        right.add(Ui.gap(16));
        Ui.Button export = new Ui.Button("Export report", Ui.Button.Kind.QUIET);
        export.addActionListener(e -> exportReport());
        right.add(export);
        sheet.add(Ui.sheetHeader("Load list  ·  biggest first", right), BorderLayout.NORTH);

        JPanel body = Ui.clear();
        body.setLayout(new BorderLayout());
        body.add(headerRow(), BorderLayout.NORTH);
        body.add(Ui.scroller(rows), BorderLayout.CENTER);
        sheet.add(body, BorderLayout.CENTER);
        return sheet;
    }

    private JComponent headerRow() {
        JPanel row = gridRow();
        String[] heads = {"Appliance", "Watts", "Hours/day", "kWh/month", "Rs/month", "Share of load", ""};
        for (int i = 0; i < heads.length; i++) {
            JLabel l = Ui.caption(heads[i], Ui.MUTED);
            if (i >= 1 && i <= 4) {
                l.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            addCell(row, l, i);
        }
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Ui.GRAPHITE),
                BorderFactory.createEmptyBorder(0, 0, 8, 0)));
        return row;
    }

    private static JPanel gridRow() {
        JPanel row = Ui.clear();
        row.setLayout(new GridBagLayout());
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private static void addCell(JPanel row, JComponent cell, int col) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = col;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = WIDTHS[col] == 0 ? 1 : 0;
        c.insets = new Insets(0, col == 0 ? 0 : 14, 0, 0);
        if (WIDTHS[col] > 0) {
            Dimension d = new Dimension(WIDTHS[col], cell.getPreferredSize().height);
            cell.setPreferredSize(d);
            cell.setMinimumSize(d);
        } else {
            cell.setPreferredSize(new Dimension(120, cell.getPreferredSize().height));
        }
        row.add(cell, c);
    }

    private JComponent applianceRow(ApplianceDao.Appliance a, double totalUnits, boolean first) {
        JPanel row = gridRow();
        JLabel n = Ui.label(a.name(), Fonts.bodySemibold(16f), Ui.INK);
        addCell(row, n, 0);
        addCell(row, number(BillCalculator.formatUnits(a.watts())), 1);
        addCell(row, number(BillCalculator.formatUnits(a.hours())), 2);
        addCell(row, number(BillCalculator.formatUnits(a.monthlyUnits())), 3);
        addCell(row, number(BillCalculator.formatMoney(a.monthlyCost())), 4);
        addCell(row, new ShareBar(totalUnits > 0 ? a.monthlyUnits() / totalUnits : 0, first), 5);
        Ui.Button remove = new Ui.Button("Remove", Ui.Button.Kind.QUIET);
        remove.addActionListener(e -> removeAppliance(a.name()));
        addCell(row, remove, 6);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE),
                BorderFactory.createEmptyBorder(9, 0, 9, 0)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static JLabel number(String text) {
        JLabel l = Ui.label(text, Fonts.condensedBold(18f), Ui.INK);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    @Override
    public void refresh() {
        if (!Session.isLoggedIn()) {
            return;
        }
        try {
            show(new ApplianceDao().list(Session.email()));
        } catch (SQLException e) {
            Dialogs.databaseError(this, "load your appliances", e);
        }
    }

    void show(List<ApplianceDao.Appliance> list) {
        appliances = list;
        rows.removeAll();
        double total = 0;
        double cost = 0;
        for (ApplianceDao.Appliance a : list) {
            total += a.monthlyUnits();
            cost += a.monthlyCost();
        }
        if (list.isEmpty()) {
            rows.add(Ui.gap(22));
            rows.add(Ui.paragraph("Nothing on your load list yet. Pick a typical appliance above, "
                    + "set how many hours a day it runs, and press Add to load.", Fonts.body(15f), Ui.MUTED));
            totals.setText("");
        } else {
            for (int i = 0; i < list.size(); i++) {
                rows.add(applianceRow(list.get(i), total, i == 0));
            }
            totals.setText(String.format(Locale.ROOT, "%d ITEMS  ·  %s kWh  ·  Rs %s / MONTH",
                    list.size(), BillCalculator.formatUnits(total), BillCalculator.formatMoney(cost)));
        }
        rows.revalidate();
        rows.repaint();
    }

    void addAppliance() {
        String n = name.getText().trim();
        String error = Validation.firstError(
                Validation.applianceName(n),
                Validation.watts(watts.getText()),
                Validation.dailyHours(hours.getText()));
        if (error != null) {
            Dialogs.warn(this, error);
            return;
        }
        try {
            new ApplianceDao().add(Session.email(), n,
                    Validation.parseNumber(watts.getText()), Validation.parseNumber(hours.getText()));
            name.setText("");
            watts.setText("");
            hours.setText("");
            preset.setSelectedIndex(0);
            if (shell != null) {
                shell.refreshAll();
            } else {
                refresh();
            }
        } catch (SQLException e) {
            Dialogs.databaseError(this, "save the appliance", e);
        }
    }

    void removeAppliance(String applianceName) {
        if (!Dialogs.confirm(this, "Remove " + applianceName + " from your load list?")) {
            return;
        }
        try {
            new ApplianceDao().delete(Session.email(), applianceName);
            if (shell != null) {
                shell.refreshAll();
            } else {
                refresh();
            }
        } catch (SQLException e) {
            Dialogs.databaseError(this, "remove the appliance", e);
        }
    }

    void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save WattWise report");
        chooser.setSelectedFile(new File(ReportExporter.suggestedFileName(LocalDate.now())));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && !Dialogs.confirm(this, file.getName() + " already exists. Replace it?")) {
            return;
        }
        try (Writer out = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            BillDao.Reading reading = new BillDao().latest(Session.email());
            ReportExporter.write(out, Session.name(), Session.email(), reading,
                    new ApplianceDao().list(Session.email()), LocalDate.now());
            Dialogs.info(this, "Saved the report to " + file.getName() + ".");
        } catch (SQLException e) {
            Dialogs.databaseError(this, "build the report", e);
        } catch (IOException e) {
            Dialogs.warn(this, "Could not save the report: " + e.getMessage());
        }
    }

    private static void styleCombo(JComboBox<Object> combo) {
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = Ui.smooth(g);
                        int s = Math.min(getWidth(), getHeight()) - 6;
                        int x = (getWidth() - s) / 2;
                        int y = (getHeight() - s) / 2 - 2;
                        g2.setColor(Ui.SIGNAL);
                        g2.fillRect(x, y, s, s);
                        g2.setColor(Ui.GRAPHITE);
                        g2.setStroke(new BasicStroke(2.2f));
                        int cx = x + s / 2;
                        int cy = y + s / 2;
                        g2.drawPolyline(new int[]{cx - 5, cx, cx + 5}, new int[]{cy - 2, cy + 3, cy - 2}, 3);
                        g2.dispose();
                    }
                };
                b.setBorder(BorderFactory.createEmptyBorder());
                b.setContentAreaFilled(false);
                b.setFocusable(false);
                b.setPreferredSize(new Dimension(30, 30));
                return b;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            }
        });
        combo.setOpaque(false);
        combo.setFont(Fonts.body(16f));
        combo.setForeground(Ui.INK);
        combo.setBackground(Ui.PAPER);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Ui.LINE),
                BorderFactory.createEmptyBorder(4, 0, 6, 0)));
        combo.setMaximumRowCount(12);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                l.setFont(Fonts.body(15f));
                l.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                l.setOpaque(index >= 0);
                l.setBackground(selected ? Ui.SIGNAL : Ui.PAPER);
                l.setForeground(index < 0 && PICK.equals(value) ? Ui.MUTED : Ui.INK);
                return l;
            }
        });
    }

    /** A thin yellow bar showing an appliance's share of the whole load. */
    static final class ShareBar extends JComponent {

        private final double share;
        private final boolean leader;

        ShareBar(double share, boolean leader) {
            this.share = Math.max(0, Math.min(1, share));
            this.leader = leader;
            setPreferredSize(new Dimension(170, 24));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int barW = getWidth() - 46;
            int y = getHeight() / 2 - 5;
            g2.setColor(Ui.CONCRETE);
            g2.fillRect(0, y, barW, 10);
            g2.setColor(leader ? Ui.SIGNAL : Ui.GRAPHITE);
            g2.fillRect(0, y, (int) Math.round(barW * share), 10);
            if (leader) {
                g2.setColor(Ui.GRAPHITE);
                g2.drawRect(0, y, (int) Math.round(barW * share) - 1, 9);
            }
            g2.setFont(Fonts.condensedBold(15f));
            g2.setColor(Ui.INK);
            String pct = share > 0 && share < 0.005 ? "<1%" : Math.round(share * 100) + "%";
            g2.drawString(pct, getWidth() - g2.getFontMetrics().stringWidth(pct), getHeight() / 2 + 5);
            g2.dispose();
        }
    }
}
