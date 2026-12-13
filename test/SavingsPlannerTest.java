import static org.junit.Assert.*;

import java.util.List;
import org.junit.Test;

public class SavingsPlannerTest {

    private static ApplianceDao.Appliance a(String name, double watts, double hours) {
        return new ApplianceDao.Appliance(name, watts, hours);
    }

    @Test
    public void cutsTheBiggestConsumerFirst() {
        // AC: 1500 W -> 45 units a month for each daily hour.
        SavingsPlanner.Plan plan = SavingsPlanner.plan(List.of(a("Fan", 75, 10), a("AC", 1500, 8)), 45);
        assertEquals(1, plan.steps().size());
        SavingsPlanner.Step step = plan.steps().get(0);
        assertEquals("AC", step.appliance());
        assertEquals(1.0, step.hoursCut(), 0.001);
        assertEquals(7.0, step.newHours(), 0.001);
        assertEquals(45.0, step.unitsSaved(), 0.001);
        assertTrue(plan.reachesTarget());
    }

    @Test
    public void roundsCutsUpToQuarterHours() {
        SavingsPlanner.Plan plan = SavingsPlanner.plan(List.of(a("AC", 1500, 8)), 50);
        assertEquals(1.25, plan.steps().get(0).hoursCut(), 0.001);
    }

    @Test
    public void neverCutsMoreThanHalfAndMovesToTheNextAppliance() {
        SavingsPlanner.Plan plan = SavingsPlanner.plan(List.of(a("Heater", 2000, 2), a("TV", 100, 6)), 70);
        assertEquals(2, plan.steps().size());
        assertEquals(1.0, plan.steps().get(0).newHours(), 0.001);
        assertEquals("TV", plan.steps().get(1).appliance());
    }

    @Test
    public void leavesTheRefrigeratorAlone() {
        SavingsPlanner.Plan plan = SavingsPlanner.plan(List.of(a("Refrigerator", 150, 24)), 20);
        assertTrue(plan.steps().isEmpty());
        assertFalse(plan.reachesTarget());
        assertEquals(20.0, plan.shortfall(), 0.001);
    }

    @Test
    public void reportsShortfallWhenCutsAreNotEnough() {
        SavingsPlanner.Plan plan = SavingsPlanner.plan(List.of(a("TV", 100, 2)), 100);
        assertFalse(plan.reachesTarget());
        assertEquals(97.0, plan.shortfall(), 0.001);
    }

    @Test
    public void nothingToDoWhenNoSavingIsNeeded() {
        SavingsPlanner.Plan plan = SavingsPlanner.plan(List.of(a("AC", 1500, 8)), 0);
        assertTrue(plan.steps().isEmpty());
        assertTrue(plan.reachesTarget());
    }

    @Test
    public void stepMoneyUsesTheRate() {
        SavingsPlanner.Step step = new SavingsPlanner.Step("AC", 8, 7, 45);
        assertEquals(292.5, step.moneySaved(), 0.001);
    }
}
