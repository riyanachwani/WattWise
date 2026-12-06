import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;

/** Creates a fresh in-memory H2 database (MySQL mode) with the WattWise tables. */
final class TestDatabase {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestDatabase() {
    }

    static Database.ConnectionProvider create() throws SQLException {
        String url = "jdbc:h2:mem:wattwise" + COUNTER.incrementAndGet()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        try (Connection con = DriverManager.getConnection(url);
                Statement st = con.createStatement()) {
            st.execute("CREATE TABLE signup (name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(150) NOT NULL PRIMARY KEY, password VARCHAR(255) NOT NULL)");
            st.execute("CREATE TABLE powerconsumed (id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "email VARCHAR(150) NOT NULL, name VARCHAR(100) NOT NULL, consumption DOUBLE NOT NULL)");
            st.execute("CREATE TABLE cost (email VARCHAR(150) NOT NULL, units DOUBLE NOT NULL, "
                    + "total_cost DOUBLE NOT NULL)");
        }
        Database.ConnectionProvider provider = () -> DriverManager.getConnection(url);
        SchemaMigrator.migrate(provider);
        return provider;
    }
}
