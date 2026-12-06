import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Brings an existing WattWise database up to date when the app starts, so
 * people with a database from an older version do not have to change it by
 * hand. Every step is safe to run more than once.
 */
public final class SchemaMigrator {

    private SchemaMigrator() {
    }

    public static void migrate(Database.ConnectionProvider connections) throws SQLException {
        try (Connection con = connections.get()) {
            if (!hasColumn(con, "powerconsumed", "watts")) {
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("ALTER TABLE powerconsumed ADD COLUMN watts DOUBLE NULL");
                }
            }
            try (Statement st = con.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS bill_history ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "email VARCHAR(150) NOT NULL, "
                        + "recorded_on DATE NOT NULL, "
                        + "units DOUBLE NOT NULL, "
                        + "total_cost DOUBLE NOT NULL)");
            }
        }
    }

    static boolean hasColumn(Connection con, String table, String column) throws SQLException {
        DatabaseMetaData meta = con.getMetaData();
        for (String t : new String[]{table, table.toUpperCase()}) {
            for (String c : new String[]{column, column.toUpperCase()}) {
                try (ResultSet rs = meta.getColumns(con.getCatalog(), null, t, c)) {
                    if (rs.next()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
