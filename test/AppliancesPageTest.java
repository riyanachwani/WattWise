import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class AppliancesPageTest {

    private static final String EMAIL = "riya@example.com";
    private PageTestSupport support;
    private AppliancesPage page;

    @Before
    public void setUp() throws Exception {
        support = PageTestSupport.start(EMAIL);
        page = new AppliancesPage();
        page.refresh();
    }

    @After
    public void tearDown() {
        PageTestSupport.stop();
    }

    @Test
    public void pickingATypicalApplianceFillsNameAndWatts() {
        page.preset.setSelectedIndex(2);
        ApplianceCatalog.Preset picked = ApplianceCatalog.presets().get(1);
        assertEquals(picked.name(), page.name.getText());
        assertEquals(BillCalculator.formatUnits(picked.watts()), page.watts.getText());
    }

    @Test
    public void addsAnApplianceAndClearsTheForm() throws Exception {
        page.name.setText("Air conditioner");
        page.watts.setText("1500");
        page.hours.setText("6");
        page.addAppliance();
        assertTrue(support.messages.isEmpty());
        assertEquals(1, page.appliances.size());
        assertEquals(270, page.appliances.get(0).monthlyUnits(), 0.001);
        assertEquals("", page.name.getText());
    }

    @Test
    public void refusesMissingWatts() throws Exception {
        page.name.setText("Heater");
        page.hours.setText("2");
        page.addAppliance();
        assertEquals(1, support.messages.size());
        assertTrue(new ApplianceDao().list(EMAIL).isEmpty());
    }

    @Test
    public void removesOnlyAfterConfirming() throws Exception {
        new ApplianceDao().add(EMAIL, "Television", 100, 4);
        page.refresh();
        support.confirmAnswer = false;
        page.removeAppliance("Television");
        assertEquals(1, new ApplianceDao().list(EMAIL).size());
        support.confirmAnswer = true;
        page.removeAppliance("Television");
        assertTrue(new ApplianceDao().list(EMAIL).isEmpty());
        assertTrue(page.appliances.isEmpty());
    }
}
