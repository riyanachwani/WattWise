import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Writes a WattWise report as CSV, so the bill and appliance breakdown can
 * be opened in a spreadsheet or kept for the month.
 */
public final class ReportExporter {

    private ReportExporter() {
    }

    public static void write(Appendable out, String name, String email, BillDao.Reading reading,
            List<ApplianceDao.Appliance> appliances, LocalDate date) throws IOException {
        line(out, "WattWise report", date.toString());
        line(out, "Name", name);
        line(out, "Email", email);
        out.append("\n");
        line(out, "Meter reading (kWh)", "Rate (Rs per kWh)", "Bill (Rs)");
        if (reading == null) {
            line(out, "No reading saved", "", "");
        } else {
            line(out, number(reading.units()), number(BillCalculator.RATE_PER_UNIT), number(reading.totalCost()));
        }
        out.append("\n");
        line(out, "Appliance", "Watts", "Hours per day", "kWh per month", "Rs per month", "Share of load (%)");
        double totalUnits = 0;
        double totalCost = 0;
        for (ApplianceDao.Appliance a : appliances) {
            totalUnits += a.monthlyUnits();
            totalCost += a.monthlyCost();
        }
        for (ApplianceDao.Appliance a : appliances) {
            double share = totalUnits > 0 ? a.monthlyUnits() * 100 / totalUnits : 0;
            line(out, a.name(), number(a.watts()), number(a.hours()), number(a.monthlyUnits()),
                    number(a.monthlyCost()), number(share));
        }
        line(out, "Total", "", "", number(totalUnits), number(totalCost), appliances.isEmpty() ? "0" : "100");
    }

    /** The file name WattWise suggests, like wattwise-report-2026-12.csv. */
    public static String suggestedFileName(LocalDate date) {
        return String.format(Locale.ROOT, "wattwise-report-%d-%02d.csv", date.getYear(), date.getMonthValue());
    }

    static String number(double value) {
        return String.format(Locale.ROOT, "%.2f", BillCalculator.round(value));
    }

    /** Quotes a CSV field when it contains a comma, quote or line break. */
    static String field(String value) {
        String v = value == null ? "" : value;
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static void line(Appendable out, String... fields) throws IOException {
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                out.append(',');
            }
            out.append(field(fields[i]));
        }
        out.append('\n');
    }
}
