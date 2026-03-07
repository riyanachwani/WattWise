import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.Test;

public class DatabaseTest {

    @Test
    public void usesDefaultsWhenNothingIsConfigured() throws Exception {
        Path missing = Files.createTempDirectory("ww").resolve("none.properties");
        Properties p = Database.load(new HashMap<>(), missing);
        assertEquals(Database.DEFAULT_URL, p.getProperty("db.url"));
        assertEquals(Database.DEFAULT_USER, p.getProperty("db.user"));
    }

    @Test
    public void readsTheSettingsFile() throws Exception {
        Path file = Files.createTempFile("db", ".properties");
        Files.writeString(file, "db.url=jdbc:mysql://db:3306/WattWise\ndb.user=app\ndb.password=pw \n");
        Properties p = Database.load(new HashMap<>(), file);
        assertEquals("jdbc:mysql://db:3306/WattWise", p.getProperty("db.url"));
        assertEquals("app", p.getProperty("db.user"));
        assertEquals("pw", p.getProperty("db.password"));
    }

    @Test
    public void environmentOverridesTheFile() throws Exception {
        Path file = Files.createTempFile("db", ".properties");
        Files.writeString(file, "db.user=app\n");
        Map<String, String> env = new HashMap<>();
        env.put("WATTWISE_DB_USER", "ci");
        env.put("WATTWISE_DB_PASSWORD", "");
        Properties p = Database.load(env, file);
        assertEquals("ci", p.getProperty("db.user"));
        assertEquals(Database.DEFAULT_PASSWORD, p.getProperty("db.password"));
    }
}
