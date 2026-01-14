/**
 * Remembers who is logged in, so screens act on that account instead of
 * asking for an email address each time.
 */
public final class Session {

    private static String email;
    private static String name;

    private Session() {
    }

    public static synchronized void start(String userEmail, String userName) {
        email = userEmail;
        name = userName;
    }

    public static synchronized void end() {
        email = null;
        name = null;
    }

    public static synchronized boolean isLoggedIn() {
        return email != null;
    }

    public static synchronized String email() {
        return email;
    }

    public static synchronized String name() {
        return name;
    }
}
