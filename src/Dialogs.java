import java.awt.Component;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 * Message dialogs used across the app, so errors reach the user instead of
 * only being printed to the console.
 */
public final class Dialogs {

    private static final Logger LOG = Logger.getLogger(Dialogs.class.getName());
    private static final String TITLE = "WattWise";

    /** Where messages go. The screens use message boxes; tests swap in a recorder. */
    interface Sink {
        void show(Component parent, String message, int type);

        boolean confirm(Component parent, String message);
    }

    static final Sink MESSAGE_BOXES = new Sink() {
        @Override
        public void show(Component parent, String message, int type) {
            JOptionPane.showMessageDialog(parent, message, TITLE, type);
        }

        @Override
        public boolean confirm(Component parent, String message) {
            return JOptionPane.showConfirmDialog(parent, message, TITLE,
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
        }
    };

    static Sink sink = MESSAGE_BOXES;

    private Dialogs() {
    }

    public static void info(Component parent, String message) {
        sink.show(parent, message, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        sink.show(parent, message, JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return sink.confirm(parent, message);
    }

    /** Logs a database error and tells the user in plain words. */
    public static void databaseError(Component parent, String action, SQLException e) {
        LOG.log(Level.WARNING, "Database error while trying to " + action, e);
        sink.show(parent, databaseMessage(action, e), JOptionPane.ERROR_MESSAGE);
    }

    static String databaseMessage(String action, SQLException e) {
        String state = e.getSQLState();
        String hint;
        if (state != null && state.startsWith("08")) {
            hint = "WattWise could not connect to the database. Check that MySQL is running "
                    + "and that db.properties has the right details.";
        } else if (state != null && state.startsWith("28")) {
            hint = "The database rejected the user name or password in db.properties.";
        } else if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
            hint = "The MySQL driver is missing. Run scripts/fetch-libs.sh and add lib/ to the classpath.";
        } else {
            hint = "Something went wrong with the database. Please try again.";
        }
        return "Could not " + action + ".\n" + hint;
    }
}
