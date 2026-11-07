import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts the WattWise desktop app on the log-in window.
 */
public final class WattWise {

    private WattWise() {
    }

    public static void main(String[] args) {
        Ui.tuneSystemDialogs();
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            Logger.getLogger(WattWise.class.getName()).log(Level.WARNING, "Could not set the look and feel", ex);
        }
        try {
            SchemaMigrator.migrate(Database::getConnection);
        } catch (java.sql.SQLException ex) {
            // The screens explain database problems when they happen.
            Logger.getLogger(WattWise.class.getName()).log(Level.WARNING, "Could not update the database", ex);
        }
        SwingUtilities.invokeLater(() -> AuthWindow.open(null));
    }
}
