import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the appliances a user runs (the powerconsumed table).
 */
public class ApplianceDao {

    /** An appliance and the hours a day it runs. */
    public record Appliance(String name, double hours) {
    }

    private final Database.ConnectionProvider connections;

    public ApplianceDao() {
        this(Database::getConnection);
    }

    public ApplianceDao(Database.ConnectionProvider connections) {
        this.connections = connections;
    }

    public void add(String email, String name, double hours) throws SQLException {
        String sql = "INSERT INTO powerconsumed (email, name, consumption) VALUES (?, ?, ?)";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, name.trim());
            ps.setDouble(3, hours);
            ps.executeUpdate();
        }
    }

    /**
     * Removes an appliance by name, ignoring case.
     *
     * @return how many entries were removed (0 if none matched)
     */
    public int delete(String email, String name) throws SQLException {
        String sql = "DELETE FROM powerconsumed WHERE email = ? AND LOWER(name) = ?";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, name.trim().toLowerCase());
            return ps.executeUpdate();
        }
    }

    /** The user's appliances, with entries of the same name added together. */
    public List<Appliance> list(String email) throws SQLException {
        String sql = "SELECT MIN(name) AS name, SUM(consumption) AS hours FROM powerconsumed "
                + "WHERE email = ? GROUP BY LOWER(name) ORDER BY hours DESC, name";
        List<Appliance> result = new ArrayList<>();
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Appliance(rs.getString("name"), rs.getDouble("hours")));
                }
            }
        }
        return result;
    }

    /** The appliance with the most total hours, or null if none were added. */
    public Appliance topConsumer(String email) throws SQLException {
        List<Appliance> all = list(email);
        return all.isEmpty() ? null : all.get(0);
    }
}
