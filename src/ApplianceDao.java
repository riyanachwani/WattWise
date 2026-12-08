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

    /** Days used to turn a daily figure into a monthly one. */
    public static final int DAYS_PER_MONTH = 30;

    /** An appliance, its power rating and the hours a day it runs. */
    public record Appliance(String name, double watts, double hours) {

        /** Estimated energy used in a month, in kWh (units). */
        public double monthlyUnits() {
            return BillCalculator.round(watts * hours * DAYS_PER_MONTH / 1000.0);
        }

        /** Estimated cost of running it for a month. */
        public double monthlyCost() {
            return BillCalculator.costFor(monthlyUnits());
        }
    }

    private final Database.ConnectionProvider connections;

    public ApplianceDao() {
        this(Database::getConnection);
    }

    public ApplianceDao(Database.ConnectionProvider connections) {
        this.connections = connections;
    }

    /** Adds an appliance using the typical wattage for its name. */
    public void add(String email, String name, double hours) throws SQLException {
        add(email, name, ApplianceCatalog.guessWatts(name), hours);
    }

    public void add(String email, String name, double watts, double hours) throws SQLException {
        String sql = "INSERT INTO powerconsumed (email, name, consumption, watts) VALUES (?, ?, ?, ?)";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, name.trim());
            ps.setDouble(3, hours);
            ps.setDouble(4, watts);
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

    /**
     * The user's appliances, biggest monthly energy use first. Entries of the
     * same name are added together; entries saved without a wattage get the
     * typical wattage for their name.
     */
    public List<Appliance> list(String email) throws SQLException {
        String sql = "SELECT MIN(name) AS name, SUM(consumption) AS hours, MAX(watts) AS watts "
                + "FROM powerconsumed WHERE email = ? GROUP BY LOWER(name)";
        List<Appliance> result = new ArrayList<>();
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("name");
                    double watts = rs.getDouble("watts");
                    if (rs.wasNull() || watts <= 0) {
                        watts = ApplianceCatalog.guessWatts(name);
                    }
                    result.add(new Appliance(name, watts, rs.getDouble("hours")));
                }
            }
        }
        result.sort((a, b) -> {
            int byUnits = Double.compare(b.monthlyUnits(), a.monthlyUnits());
            return byUnits != 0 ? byUnits : a.name().compareToIgnoreCase(b.name());
        });
        return result;
    }

    /** The appliance that uses the most energy a month, or null if none were added. */
    public Appliance topConsumer(String email) throws SQLException {
        List<Appliance> all = list(email);
        return all.isEmpty() ? null : all.get(0);
    }
}
