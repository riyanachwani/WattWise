import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SavingsPageTest {

    private static final String EMAIL = "riya@example.com";
    private PageTestSupport support;
    private SavingsPage page;

    @Before
    public void setUp() throws Exception {
        support = PageTestSupport.start(EMAIL);
        page = new SavingsPage();
    }

    @After
    public void tearDown() {
        PageTestSupport.stop();
    }

    @Test
    public void asksForAMeterReadingFirst() {
        page.refresh();
        page.target.setText("1000");
        page.buildPlanFromInput();
        assertEquals(1, support.messages.size());
        assertNull(page.plan);
    }

    @Test
    public void buildsAPlanThatReachesTheTarget() throws Exception {
        new ApplianceDao().add(EMAIL, "Air conditioner", 1500, 8);
        new BillDao().save(EMAIL, 400, BillCalculator.costFor(400));
        page.refresh();
        page.target.setText("2307.50");
        page.buildPlanFromInput();
        assertTrue(support.messages.isEmpty());
        assertEquals(45, page.plan.unitsNeeded(), 0.001);
        assertTrue(page.plan.reachesTarget());
        assertEquals("Air conditioner", page.plan.steps().get(0).appliance());
    }

    @Test
    public void rejectsANegativeTarget() throws Exception {
        new BillDao().save(EMAIL, 400, BillCalculator.costFor(400));
        page.refresh();
        page.target.setText("-5");
        page.buildPlanFromInput();
        assertEquals(1, support.messages.size());
    }
}
