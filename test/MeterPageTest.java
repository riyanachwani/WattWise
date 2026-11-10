import static org.junit.Assert.*;

import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class MeterPageTest {

    private static final String EMAIL = "riya@example.com";
    private PageTestSupport support;
    private MeterPage page;

    @Before
    public void setUp() throws Exception {
        support = PageTestSupport.start(EMAIL);
        page = new MeterPage();
        page.refresh();
    }

    @After
    public void tearDown() {
        PageTestSupport.stop();
    }

    @Test
    public void showsDashesBeforeTheFirstReading() {
        assertEquals("-------", page.display.getValue());
    }

    @Test
    public void rejectsAReadingThatIsNotANumber() throws Exception {
        page.reading.setText("lots");
        page.readMeter();
        assertEquals(1, support.messages.size());
        assertNull(new BillDao().latest(EMAIL));
    }

    @Test
    public void savesTheReadingAndShowsItOnTheDisplay() throws Exception {
        page.reading.setText("412.5");
        page.readMeter();
        assertTrue(support.messages.isEmpty());
        BillDao.Reading saved = new BillDao().latest(EMAIL);
        assertEquals(412.5, saved.units(), 0.001);
        assertEquals(2681.25, saved.totalCost(), 0.001);
        assertEquals("000412.5", page.display.getValue());
        assertEquals("", page.reading.getText());
    }

    @Test
    public void unaccountedUnitsAreTheMeterMinusTheApplianceEstimate() throws Exception {
        new ApplianceDao().add(EMAIL, "Air conditioner", 1500, 6);
        page.reading.setText("300");
        page.readMeter();
        assertEquals("30 kWh", page.gapTile.value);
    }

    @Test
    public void changeNoteComparesTheLastTwoMonths() {
        List<BillDao.MonthlyReading> history = List.of(
                new BillDao.MonthlyReading(java.time.LocalDate.of(2026, 11, 3), 400, 2600),
                new BillDao.MonthlyReading(java.time.LocalDate.of(2026, 12, 3), 500, 3250));
        assertEquals("+25% vs Nov", MeterPage.changeNote(history));
    }
}
