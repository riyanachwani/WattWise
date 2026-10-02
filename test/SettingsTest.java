import static org.junit.Assert.*;

import java.util.prefs.Preferences;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SettingsTest {

    private Preferences node;
    private Settings settings;

    @Before
    public void setUp() {
        node = Preferences.userRoot().node("wattwise-test-" + System.nanoTime());
        settings = new Settings(node);
    }

    @After
    public void tearDown() throws Exception {
        node.removeNode();
    }

    @Test
    public void startsEmpty() {
        assertEquals("", settings.rememberedEmail());
    }

    @Test
    public void remembersTheEmailInLowerCase() {
        settings.rememberEmail("  Riya@Example.com ", true);
        assertEquals("riya@example.com", settings.rememberedEmail());
    }

    @Test
    public void forgetsTheEmailWhenAskedTo() {
        settings.rememberEmail("riya@example.com", true);
        settings.rememberEmail("riya@example.com", false);
        assertEquals("", settings.rememberedEmail());
    }
}
