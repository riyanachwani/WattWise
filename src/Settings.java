import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Small preferences kept on this computer between runs, such as the email
 * to fill in on the login screen. Nothing secret is stored here.
 */
public final class Settings {

    private static final String REMEMBERED_EMAIL = "rememberedEmail";
    private static final Settings DEFAULT = new Settings(Preferences.userRoot().node("wattwise"));

    private final Preferences prefs;

    Settings(Preferences prefs) {
        this.prefs = prefs;
    }

    public static Settings get() {
        return DEFAULT;
    }

    /** The email saved with "Remember my email", or an empty string. */
    public String rememberedEmail() {
        return prefs.get(REMEMBERED_EMAIL, "");
    }

    /** Saves the email for next time, or forgets it when remember is false. */
    public void rememberEmail(String email, boolean remember) {
        if (remember && email != null && !email.isBlank()) {
            prefs.put(REMEMBERED_EMAIL, UserDao.normalizeEmail(email));
        } else {
            prefs.remove(REMEMBERED_EMAIL);
        }
        try {
            prefs.flush();
        } catch (BackingStoreException e) {
            // Not saving a convenience setting is harmless.
        }
    }
}
