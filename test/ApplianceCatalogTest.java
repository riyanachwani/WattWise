import static org.junit.Assert.*;

import org.junit.Test;

public class ApplianceCatalogTest {

    @Test
    public void presetsHavePositiveWattage() {
        assertFalse(ApplianceCatalog.presets().isEmpty());
        for (ApplianceCatalog.Preset p : ApplianceCatalog.presets()) {
            assertTrue(p.name(), p.watts() > 0);
        }
    }

    @Test
    public void guessesFromFullNames() {
        assertEquals(150, ApplianceCatalog.guessWatts("Refrigerator"), 0.01);
        assertEquals(1500, ApplianceCatalog.guessWatts("bedroom air conditioner"), 0.01);
    }

    @Test
    public void guessesFromShortNames() {
        assertEquals(1500, ApplianceCatalog.guessWatts("Bedroom AC"), 0.01);
        assertEquals(75, ApplianceCatalog.guessWatts("Fan"), 0.01);
        assertEquals(2000, ApplianceCatalog.guessWatts("geyser"), 0.01);
        assertEquals(10, ApplianceCatalog.guessWatts("WiFi"), 0.01);
    }

    @Test
    public void unknownNamesUseTheDefault() {
        assertEquals(ApplianceCatalog.DEFAULT_WATTS, ApplianceCatalog.guessWatts("Aquarium"), 0.01);
        assertEquals(ApplianceCatalog.DEFAULT_WATTS, ApplianceCatalog.guessWatts(null), 0.01);
    }

    @Test
    public void presetLabelShowsWatts() {
        assertEquals("Ceiling fan (75 W)", new ApplianceCatalog.Preset("Ceiling fan", 75).toString());
    }
}
