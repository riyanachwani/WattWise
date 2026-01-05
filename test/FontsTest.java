import static org.junit.Assert.*;

import org.junit.Test;

public class FontsTest {

    @Test
    public void loadsTheBundledTypefaces() {
        assertEquals("Barlow Condensed SemiBold", Fonts.condensed(14f).getFontName());
        assertEquals("Barlow Condensed Bold", Fonts.condensedBold(14f).getFontName());
        assertEquals("Barlow Regular", Fonts.body(14f).getFontName());
        assertEquals("Barlow SemiBold", Fonts.bodySemibold(14f).getFontName());
    }

    @Test
    public void appliesTheRequestedSize() {
        assertEquals(22f, Fonts.condensed(22f).getSize2D(), 0.001);
    }
}
