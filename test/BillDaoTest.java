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
}
