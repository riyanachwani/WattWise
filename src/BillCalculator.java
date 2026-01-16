import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Electricity bill maths, kept apart from the screens so it can be tested.
 */
public final class BillCalculator {

    /** Price charged for one unit (kWh) of electricity. */
    public static final double RATE_PER_UNIT = 6.50;

    private BillCalculator() {
    }

    /** Total bill for the given units, rounded to 2 decimal places. */
    public static double costFor(double units) {
        requireNonNegative(units, "units");
        return round(units * RATE_PER_UNIT);
    }

    /** Units that fit inside a bill amount, rounded to 2 decimal places. */
    public static double unitsFor(double bill) {
        requireNonNegative(bill, "bill");
        return round(bill / RATE_PER_UNIT);
    }

    /**
     * Units to cut so the bill drops to the desired amount. Returns 0 when
     * the current bill is already at or below the target.
     */
    public static double unitsToSave(double currentUnits, double desiredBill) {
        requireNonNegative(currentUnits, "currentUnits");
        requireNonNegative(desiredBill, "desiredBill");
        double saving = (currentUnits * RATE_PER_UNIT - desiredBill) / RATE_PER_UNIT;
        return saving <= 0 ? 0.0 : round(saving);
    }

    /** Formats an amount for display, for example 1,234.50. */
    public static String formatMoney(double amount) {
        return String.format("%,.2f", amount);
    }

    /** Formats units without needless trailing zeros, for example 120 or 12.5. */
    public static String formatUnits(double units) {
        return BigDecimal.valueOf(round(units)).stripTrailingZeros().toPlainString();
    }

    static double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static void requireNonNegative(double value, String name) {
        if (value < 0 || Double.isNaN(value)) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
    }
}
