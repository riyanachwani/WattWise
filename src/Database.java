import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the WattWise MySQL database.
 *
 * Settings are read, in order of priority, from the WATTWISE_DB_URL,
 * WATTWISE_DB_USER and WATTWISE_DB_PASSWORD environment variables, then
 * from a db.properties file in the working directory (or on the classpath),
 * and finally from the defaults below.
 */
public final class Database {

    /** Supplies a JDBC connection; lets tests swap in another database. */
    @FunctionalInterface
    public interface ConnectionProvider {
        Connection get() throws SQLException;
    }

    static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/WattWise";
    static final String DEFAULT_USER = "root";
    static final String DEFAULT_PASSWORD = "";
    static final String PROPERTIES_FILE = "db.properties";

    private static Properties settings;

    private Database() {
    }

    /** Opens a new connection. The caller is responsible for closing it. */
    public static Connection getConnection() throws SQLException {
        Properties p = settings();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }

    /** Points the app at another database, for example an in-memory one in tests. */
    static synchronized void use(String url, String user, String password) {
        Properties p = new Properties();
        p.setProperty("db.url", url);
        p.setProperty("db.user", user);
        p.setProperty("db.password", password);
        settings = p;
    }

    static synchronized Properties settings() {
        if (settings == null) {
            settings = load(System.getenv(), Paths.get(PROPERTIES_FILE));
        }
        return settings;
    }

    /** Builds the effective settings from defaults, a file and the environment. */
    static Properties load(java.util.Map<String, String> env, Path file) {
        Properties p = new Properties();
        p.setProperty("db.url", DEFAULT_URL);
        p.setProperty("db.user", DEFAULT_USER);
        p.setProperty("db.password", DEFAULT_PASSWORD);

        Properties fromFile = new Properties();
        try {
            if (file != null && Files.isRegularFile(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    fromFile.load(in);
                }
            } else {
                try (InputStream in = Database.class.getResourceAsStream("/" + PROPERTIES_FILE)) {
                    if (in != null) {
                        fromFile.load(in);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + PROPERTIES_FILE + ": " + e.getMessage());
        }
        for (String key : fromFile.stringPropertyNames()) {
            p.setProperty(key, fromFile.getProperty(key).trim());
        }

        override(p, "db.url", env.get("WATTWISE_DB_URL"));
        override(p, "db.user", env.get("WATTWISE_DB_USER"));
        override(p, "db.password", env.get("WATTWISE_DB_PASSWORD"));
        return p;
    }

    private static void override(Properties p, String key, String value) {
        if (value != null && !value.isBlank()) {
            p.setProperty(key, value);
        }
    }
}
