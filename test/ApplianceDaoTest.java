import static org.junit.Assert.*;

import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class ApplianceDaoTest {

    private static final String EMAIL = "riya@example.com";
    private Database.ConnectionProvider db;
    private ApplianceDao appliances;

    @Before
    public void setUp() throws Exception {
        db = TestDatabase.create();
        appliances = new ApplianceDao(db);
    }

    @Test
    public void listsAppliancesMostUsedFirst() throws Exception {
        appliances.add(EMAIL, "Fan", 8);
        appliances.add(EMAIL, "AC", 10);
        appliances.add(EMAIL, "TV", 3);
        List<ApplianceDao.Appliance> list = appliances.list(EMAIL);
        assertEquals(3, list.size());
        assertEquals("AC", list.get(0).name());
        assertEquals("TV", list.get(2).name());
    }

    @Test
    public void ranksByEnergyNotHours() throws Exception {
        appliances.add(EMAIL, "LED bulb", 9, 12);
        appliances.add(EMAIL, "Iron", 1000, 1);
        assertEquals("Iron", appliances.topConsumer(EMAIL).name());
    }

    @Test
    public void storesWattsAndWorksOutMonthlyUse() throws Exception {
        appliances.add(EMAIL, "Heater", 2000, 2);
        ApplianceDao.Appliance a = appliances.list(EMAIL).get(0);
        assertEquals(2000, a.watts(), 0.01);
        assertEquals(120.0, a.monthlyUnits(), 0.01);
        assertEquals(780.0, a.monthlyCost(), 0.01);
    }

    @Test
    public void oldEntriesWithoutWattsGetATypicalValue() throws Exception {
        try (java.sql.Connection con = db.get(); java.sql.Statement st = con.createStatement()) {
            st.executeUpdate("INSERT INTO powerconsumed (email, name, consumption) VALUES ('" + EMAIL + "', 'Fridge', 24)");
        }
        assertEquals(150, appliances.list(EMAIL).get(0).watts(), 0.01);
    }

    @Test
    public void topConsumerAddsUpEntriesWithTheSameName() throws Exception {
        appliances.add(EMAIL, "Fan", 100, 5);
        appliances.add(EMAIL, "fan", 100, 5);
        appliances.add(EMAIL, "Lamp", 100, 8);
        ApplianceDao.Appliance top = appliances.topConsumer(EMAIL);
        assertEquals("fan", top.name().toLowerCase());
        assertEquals(10.0, top.hours(), 0.0001);
    }

    @Test
    public void topConsumerIsNullWithoutAppliances() throws Exception {
        assertNull(appliances.topConsumer(EMAIL));
    }

    @Test
    public void deleteIgnoresCaseAndReportsMatches() throws Exception {
        appliances.add(EMAIL, "Geyser", 1);
        assertEquals(0, appliances.delete(EMAIL, "Heater"));
        assertEquals(1, appliances.delete(EMAIL, " geyser "));
        assertTrue(appliances.list(EMAIL).isEmpty());
    }

    @Test
    public void usersOnlySeeTheirOwnAppliances() throws Exception {
        appliances.add(EMAIL, "Fan", 5);
        appliances.add("other@example.com", "Fan", 5);
        assertEquals(0, appliances.delete("someone@example.com", "Fan"));
        assertEquals(1, appliances.list("other@example.com").size());
    }
}
