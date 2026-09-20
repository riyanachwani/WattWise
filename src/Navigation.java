import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Moves between screens and keeps logged-out users away from account pages.
 */
public final class Navigation {

    private Navigation() {
    }

    /** Shows the next screen at the same position and closes the current one. */
    public static void go(JFrame from, JFrame to) {
        if (from != null) {
            to.setLocation(from.getLocation());
        } else {
            to.setLocationRelativeTo(null);
        }
        to.setVisible(true);
        if (from != null) {
            from.dispose();
        }
    }

    /** Ends the session and returns to the login screen. */
    public static void logout(JFrame from) {
        Session.end();
        go(from, new Login());
    }

    /**
     * Sends the user to the login screen when nobody is logged in.
     *
     * @return true if the screen may stay open
     */
    public static boolean requireLogin(JFrame screen) {
        if (Session.isLoggedIn()) {
            return true;
        }
        SwingUtilities.invokeLater(() -> {
            Dialogs.info(screen, "Please log in first.");
            go(screen, new Login());
        });
        return false;
    }
}
