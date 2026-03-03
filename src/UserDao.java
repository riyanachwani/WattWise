import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Reads and writes user accounts in the signup table. All queries use
 * prepared statements, so input can never change the SQL.
 */
public class UserDao {

    /** A logged-in user. */
    public record User(String name, String email) {
    }

    private final Database.ConnectionProvider connections;

    public UserDao() {
        this(Database::getConnection);
    }

    public UserDao(Database.ConnectionProvider connections) {
        this.connections = connections;
    }

    /** Emails are compared without case and surrounding spaces. */
    static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM signup WHERE LOWER(email) = ?";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, normalizeEmail(email));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Creates an account with a hashed password.
     *
     * @return false if the email is already registered
     */
    public boolean register(String name, String email, String password) throws SQLException {
        if (emailExists(email)) {
            return false;
        }
        String sql = "INSERT INTO signup (name, email, password) VALUES (?, ?, ?)";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, normalizeEmail(email));
            ps.setString(3, PasswordHasher.hash(password));
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Checks an email and password.
     *
     * Accounts created before passwords were hashed still log in with their
     * plain-text password, which is then replaced by a hash.
     *
     * @return the user, or null if the email or password is wrong
     */
    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT name, email, password FROM signup WHERE LOWER(email) = ?";
        try (Connection con = connections.get();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, normalizeEmail(email));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String stored = rs.getString("password");
                User user = new User(rs.getString("name"), rs.getString("email"));
                if (PasswordHasher.isHashed(stored)) {
                    return PasswordHasher.verify(password, stored) ? user : null;
                }
                if (stored != null && stored.equals(password)) {
                    upgradePassword(con, user.email(), password);
                    return user;
                }
                return null;
            }
        }
    }

    private void upgradePassword(Connection con, String email, String password) throws SQLException {
        String sql = "UPDATE signup SET password = ? WHERE email = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hash(password));
            ps.setString(2, email);
            ps.executeUpdate();
        }
    }
}
