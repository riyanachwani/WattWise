import static org.junit.Assert.*;

import org.junit.Test;

public class BillCalculatorTest {

    @Test
    public void costUsesTheRatePerUnit() {
        assertEquals(650.0, BillCalculator.costFor(100), 0.0001);
        assertEquals(0.0, BillCalculator.costFor(0), 0.0001);
    }

    @Test
    public void costIsRoundedToTwoDecimals() {
        assertEquals(80.6, BillCalculator.costFor(12.4), 0.0001);
        assertEquals(6.5, BillCalculator.costFor(1.0000001), 0.0001);
    }

    @Test
    public void unitsForIsTheInverseOfCost() {
        assertEquals(100.0, BillCalculator.unitsFor(650), 0.0001);
    }

    @Test
    public void unitsToSaveReachesTheTarget() {
        // 200 units cost 1300; a target of 650 means cutting 100 units.
        assertEquals(100.0, BillCalculator.unitsToSave(200, 650), 0.0001);
    }

    @Test
    public void noSavingNeededWhenTargetIsAlreadyMet() {
        assertEquals(0.0, BillCalculator.unitsToSave(100, 650), 0.0001);
        assertEquals(0.0, BillCalculator.unitsToSave(100, 1000), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeUnitsAreRejected() {
        BillCalculator.costFor(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeTargetIsRejected() {
        BillCalculator.unitsToSave(10, -5);
    }

    @Test
    public void formatsMoneyAndUnits() {
        assertEquals("1,234.50", BillCalculator.formatMoney(1234.5));
        assertEquals("120", BillCalculator.formatUnits(120.0));
        assertEquals("12.5", BillCalculator.formatUnits(12.50));
    }
}
