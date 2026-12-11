import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class BillDaoTest {

    private static final String EMAIL = "riya@example.com";
    private BillDao bills;

    @Before
    public void setUp() throws Exception {
        bills = new BillDao(TestDatabase.create());
    }

    @Test
    public void noReadingBeforeTheFirstSave() throws Exception {
        assertNull(bills.latest(EMAIL));
    }

    @Test
    public void savesAndReadsDecimalUnits() throws Exception {
        bills.save(EMAIL, 120.5, BillCalculator.costFor(120.5));
        BillDao.Reading reading = bills.latest(EMAIL);
        assertEquals(120.5, reading.units(), 0.0001);
        assertEquals(783.25, reading.totalCost(), 0.0001);
    }

    @Test
    public void newReadingReplacesTheOldOne() throws Exception {
        bills.save(EMAIL, 100, 650);
        bills.save(EMAIL, 80, 520);
        assertEquals(80.0, bills.latest(EMAIL).units(), 0.0001);
    }

    @Test
    public void keepsOneHistoryEntryPerMonthOldestFirst() throws Exception {
        bills.save(EMAIL, 100, 650, java.time.LocalDate.of(2026, 9, 3));
        bills.save(EMAIL, 140, 910, java.time.LocalDate.of(2026, 10, 2));
        bills.save(EMAIL, 120, 780, java.time.LocalDate.of(2026, 10, 28));
        bills.save(EMAIL, 90, 585, java.time.LocalDate.of(2026, 11, 30));
        java.util.List<BillDao.MonthlyReading> history = bills.history(EMAIL, 12);
        assertEquals(3, history.size());
        assertEquals(100.0, history.get(0).units(), 0.001);
        assertEquals(120.0, history.get(1).units(), 0.001);
        assertEquals(90.0, history.get(2).units(), 0.001);
    }

    @Test
    public void historyIsLimitedToTheLatestMonths() throws Exception {
        for (int m = 1; m <= 8; m++) {
            bills.save(EMAIL, m * 10, m * 65, java.time.LocalDate.of(2026, m, 15));
        }
        java.util.List<BillDao.MonthlyReading> history = bills.history(EMAIL, 6);
        assertEquals(6, history.size());
        assertEquals(30.0, history.get(0).units(), 0.001);
        assertEquals(80.0, history.get(5).units(), 0.001);
    }
}
