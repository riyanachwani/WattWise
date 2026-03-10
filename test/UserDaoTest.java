import static org.junit.Assert.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.Before;
import org.junit.Test;

public class UserDaoTest {

    private Database.ConnectionProvider db;
    private UserDao users;

    @Before
    public void setUp() throws Exception {
        db = TestDatabase.create();
        users = new UserDao(db);
    }

    @Test
    public void registersAndLogsIn() throws Exception {
        assertTrue(users.register("Riya", "riya@example.com", "secret1"));
        UserDao.User user = users.authenticate("riya@example.com", "secret1");
        assertNotNull(user);
        assertEquals("Riya", user.name());
    }

    @Test
    public void storesAHashNotThePassword() throws Exception {
        users.register("Riya", "riya@example.com", "secret1");
        assertTrue(PasswordHasher.isHashed(storedPassword("riya@example.com")));
    }

    @Test
    public void emailIsCaseInsensitive() throws Exception {
        users.register("Riya", "Riya@Example.com", "secret1");
        assertTrue(users.emailExists("riya@example.com"));
        assertNotNull(users.authenticate("  RIYA@example.com ", "secret1"));
        assertFalse(users.register("Other", "riya@EXAMPLE.com", "secret2"));
    }

    @Test
    public void wrongPasswordOrUnknownEmailFails() throws Exception {
        users.register("Riya", "riya@example.com", "secret1");
        assertNull(users.authenticate("riya@example.com", "wrong-one"));
        assertNull(users.authenticate("nobody@example.com", "secret1"));
    }

    @Test
    public void sqlInjectionDoesNotLogIn() throws Exception {
        users.register("Riya", "riya@example.com", "secret1");
        assertNull(users.authenticate("riya@example.com' OR '1'='1", "x' OR '1'='1"));
    }

    @Test
    public void oldPlainTextPasswordStillWorksAndIsUpgraded() throws Exception {
        try (Connection con = db.get(); Statement st = con.createStatement()) {
            st.executeUpdate("INSERT INTO signup VALUES ('Old', 'old@example.com', 'legacy1')");
        }
        assertNotNull(users.authenticate("old@example.com", "legacy1"));
        String stored = storedPassword("old@example.com");
        assertTrue(PasswordHasher.isHashed(stored));
        assertNotNull(users.authenticate("old@example.com", "legacy1"));
        assertNull(users.authenticate("old@example.com", stored));
    }

    private String storedPassword(String email) throws Exception {
        try (Connection con = db.get();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT password FROM signup WHERE email = '" + email + "'")) {
            assertTrue(rs.next());
            return rs.getString(1);
        }
    }
}
