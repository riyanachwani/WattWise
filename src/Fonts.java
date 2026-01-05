import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The two typefaces WattWise uses, bundled under src/fonts (SIL Open Font
 * License, see OFL.txt): Barlow Condensed for headings and meter numbers,
 * Barlow for body text. Falls back to the system sans-serif font if a file
 * can't be loaded.
 */
public final class Fonts {

    private static final Font CONDENSED = load("BarlowCondensed-SemiBold.ttf");
    private static final Font CONDENSED_BOLD = load("BarlowCondensed-Bold.ttf");
    private static final Font BODY = load("Barlow-Regular.ttf");
    private static final Font BODY_SEMIBOLD = load("Barlow-SemiBold.ttf");

    private Fonts() {
    }

    /** Condensed semibold, for labels, numbers and navigation. */
    public static Font condensed(float size) {
        return CONDENSED.deriveFont(size);
    }

    /** Condensed bold, for page titles and big figures. */
    public static Font condensedBold(float size) {
        return CONDENSED_BOLD.deriveFont(size);
    }

    /** Regular body text. */
    public static Font body(float size) {
        return BODY.deriveFont(size);
    }

    /** Semibold body text, for emphasis. */
    public static Font bodySemibold(float size) {
        return BODY_SEMIBOLD.deriveFont(size);
    }

    private static Font load(String file) {
        try (InputStream in = Fonts.class.getResourceAsStream("/fonts/" + file)) {
            if (in == null) {
                throw new IOException("Missing font resource " + file);
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            Logger.getLogger(Fonts.class.getName()).log(Level.WARNING, "Could not load " + file, e);
            return new Font(Font.SANS_SERIF, file.contains("SemiBold") || file.contains("Bold") ? Font.BOLD : Font.PLAIN, 12);
        }
    }
}
