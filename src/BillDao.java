import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores each user's latest meter reading and bill (the cost table).
 */
public class BillDao {

    /** A meter reading and the bill worked out from it. */
    public record Reading(double units, double totalCost) {
    }

    /** One month's saved reading. */
    public record MonthlyReading(LocalDate date, double units, double totalCost) {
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
        save(email, units, totalCost, LocalDate.now());
    }

    /**
     * Saves a reading taken on the given day. The monthly history keeps one
     * reading per month, so saving again in the same month replaces it.
     */
    public void save(String email, double units, double totalCost, LocalDate date) throws SQLException {
        LocalDate monthStart = date.withDayOfMonth(1);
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
                try (PreparedStatement clearMonth = con.prepareStatement(
                        "DELETE FROM bill_history WHERE email = ? AND recorded_on >= ? AND recorded_on < ?");
                        PreparedStatement addMonth = con.prepareStatement(
                                "INSERT INTO bill_history (email, recorded_on, units, total_cost) VALUES (?, ?, ?, ?)")) {
                    clearMonth.setString(1, email);
                    clearMonth.setDate(2, java.sql.Date.valueOf(monthStart));
                    clearMonth.setDate(3, java.sql.Date.valueOf(monthStart.plusMonths(1)));
                    clearMonth.executeUpdate();
                    addMonth.setString(1, email);
                    addMonth.setDate(2, java.sql.Date.valueOf(date));
                    addMonth.setDouble(3, units);
                    addMonth.setDouble(4, totalCost);
                    addMonth.executeUpdate();
                }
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

    /** Up to the last {@code months} monthly readings, oldest first. */
    public List<MonthlyReading> history(String email, int months) throws SQLException {
        String sql = "SELECT recorded_on, units, total_cost FROM bill_history "
                + "WHERE email = ? ORDER BY recorded_on DESC";
        List<MonthlyReading> result = new ArrayList<>();
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next() && result.size() < months) {
                    result.add(new MonthlyReading(rs.getDate("recorded_on").toLocalDate(),
                            rs.getDouble("units"), rs.getDouble("total_cost")));
                }
            }
        }
        Collections.reverse(result);
        return result;
    }
}
