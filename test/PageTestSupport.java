import java.awt.Component;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Points the pages at a fresh in-memory database and records their messages. */
final class PageTestSupport implements Dialogs.Sink {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    final List<String> messages = new ArrayList<>();
    boolean confirmAnswer = true;

    static PageTestSupport start(String email) throws SQLException {
        String url = "jdbc:h2:mem:pages" + COUNTER.incrementAndGet()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        try (Connection con = DriverManager.getConnection(url, "sa", "");
                Statement st = con.createStatement()) {
            st.execute("CREATE TABLE signup (name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(150) NOT NULL PRIMARY KEY, password VARCHAR(255) NOT NULL)");
            st.execute("CREATE TABLE powerconsumed (id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "email VARCHAR(150) NOT NULL, name VARCHAR(100) NOT NULL, consumption DOUBLE NOT NULL)");
            st.execute("CREATE TABLE cost (email VARCHAR(150) NOT NULL, units DOUBLE NOT NULL, "
                    + "total_cost DOUBLE NOT NULL)");
        }
        Database.use(url, "sa", "");
        SchemaMigrator.migrate(Database::getConnection);
        new UserDao().register("Riya", email, "secret123");
        Session.start(email, "Riya");
        PageTestSupport support = new PageTestSupport();
        Dialogs.sink = support;
        return support;
    }

    static void stop() {
        Dialogs.sink = Dialogs.MESSAGE_BOXES;
        Session.end();
    }

    @Override
    public void show(Component parent, String message, int type) {
        messages.add(message);
    }

    @Override
    public boolean confirm(Component parent, String message) {
        messages.add(message);
        return confirmAnswer;
    }
}
