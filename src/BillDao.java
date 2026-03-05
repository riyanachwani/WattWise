import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Stores each user's latest meter reading and bill (the cost table).
 */
public class BillDao {

    /** A meter reading and the bill worked out from it. */
    public record Reading(double units, double totalCost) {
    }

    private final Database.ConnectionProvider connections;

    public BillDao() {
        this(Database::getConnection);
    }

    public BillDao(Database.ConnectionProvider connections) {
        this.connections = connections;
    }

    /**
     * Saves a reading as the user's current one, replacing any older reading
     * in a single transaction so the optimizer always sees the latest bill.
     */
    public void save(String email, double units, double totalCost) throws SQLException {
        try (Connection con = connections.get()) {
            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try (PreparedStatement delete = con.prepareStatement("DELETE FROM cost WHERE email = ?");
                    PreparedStatement insert = con.prepareStatement(
                            "INSERT INTO cost (email, units, total_cost) VALUES (?, ?, ?)")) {
                delete.setString(1, email);
                delete.executeUpdate();
                insert.setString(1, email);
                insert.setDouble(2, units);
                insert.setDouble(3, totalCost);
                insert.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    /** The user's saved reading, or null if they have not saved one yet. */
    public Reading latest(String email) throws SQLException {
        String sql = "SELECT units, total_cost FROM cost WHERE email = ?";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Reading(rs.getDouble("units"), rs.getDouble("total_cost")) : null;
            }
        }
    }
}
