import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns "use N fewer units a month" into a concrete plan: which appliances
 * to run for less time each day, and by how much.
 *
 * It starts with the appliance that uses the most energy, never cuts any
 * appliance by more than half of its daily hours, leaves always-on
 * essentials like the refrigerator alone, and works in quarter hours.
 */
public final class SavingsPlanner {

    /** Largest share of an appliance's daily hours the plan will cut. */
    static final double MAX_CUT_SHARE = 0.5;
    private static final double STEP_HOURS = 0.25;
    private static final String[] ESSENTIALS = {"fridge", "refrigerator", "router", "wi-fi", "wifi"};

    /** One change in the plan. */
    public record Step(String appliance, double currentHours, double newHours, double unitsSaved) {

        public double hoursCut() {
            return BillCalculator.round(currentHours - newHours);
        }

        public double moneySaved() {
            return BillCalculator.costFor(unitsSaved);
        }
    }

    /** The full plan and whether it reaches the target. */
    public record Plan(List<Step> steps, double unitsNeeded, double unitsSaved) {

        public boolean reachesTarget() {
            return unitsSaved + 1e-9 >= unitsNeeded;
        }

        public double shortfall() {
            return reachesTarget() ? 0 : BillCalculator.round(unitsNeeded - unitsSaved);
        }
    }

    private SavingsPlanner() {
    }

    public static Plan plan(List<ApplianceDao.Appliance> appliances, double unitsToSave) {
        List<ApplianceDao.Appliance> ordered = new ArrayList<>(appliances);
        ordered.sort((a, b) -> Double.compare(b.monthlyUnits(), a.monthlyUnits()));
        List<Step> steps = new ArrayList<>();
        double remaining = Math.max(0, unitsToSave);
        double saved = 0;
        for (ApplianceDao.Appliance a : ordered) {
            if (remaining <= 1e-9) {
                break;
            }
            if (isEssential(a.name()) || a.watts() <= 0 || a.hours() <= 0) {
                continue;
            }
            double unitsPerHour = a.watts() * ApplianceDao.DAYS_PER_MONTH / 1000.0;
            double maxCut = floorToStep(a.hours() * MAX_CUT_SHARE);
            if (maxCut <= 0) {
                continue;
            }
            double cut = Math.min(maxCut, ceilToStep(remaining / unitsPerHour));
            double unitsSaved = BillCalculator.round(cut * unitsPerHour);
            steps.add(new Step(a.name(), a.hours(), BillCalculator.round(a.hours() - cut), unitsSaved));
            remaining -= unitsSaved;
            saved += unitsSaved;
        }
        return new Plan(steps, BillCalculator.round(Math.max(0, unitsToSave)), BillCalculator.round(saved));
    }

    static boolean isEssential(String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        for (String e : ESSENTIALS) {
            if (n.contains(e)) {
                return true;
            }
        }
        return false;
    }

    private static double floorToStep(double hours) {
        return Math.floor(hours / STEP_HOURS + 1e-9) * STEP_HOURS;
    }

    private static double ceilToStep(double hours) {
        return Math.ceil(hours / STEP_HOURS - 1e-9) * STEP_HOURS;
    }
}
