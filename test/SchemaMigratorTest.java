import static org.junit.Assert.*;

import java.sql.Connection;
import java.sql.Statement;
import org.junit.Test;

public class SchemaMigratorTest {

    @Test
    public void addsTheWattsColumnAndHistoryTable() throws Exception {
        Database.ConnectionProvider db = TestDatabase.create();
        try (Connection con = db.get()) {
            assertTrue(SchemaMigrator.hasColumn(con, "powerconsumed", "watts"));
            assertTrue(SchemaMigrator.hasColumn(con, "bill_history", "recorded_on"));
        }
    }

    @Test
    public void runningTwiceIsSafe() throws Exception {
        Database.ConnectionProvider db = TestDatabase.create();
        SchemaMigrator.migrate(db);
        try (Connection con = db.get(); Statement st = con.createStatement()) {
            st.executeUpdate("INSERT INTO powerconsumed (email, name, consumption, watts) VALUES ('a@b.co', 'Fan', 5, 75)");
        }
    }
}
