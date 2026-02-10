import static org.junit.Assert.*;

import org.junit.Test;

public class SegmentDisplayTest {

    @Test
    public void rightAlignsAndFoldsTheDecimalPoint() {
        SegmentDisplay.Cell[] cells = SegmentDisplay.cells("412.5", 6);
        assertEquals(6, cells.length);
        assertEquals(' ', cells[0].ch());
        assertEquals(' ', cells[1].ch());
        assertEquals('4', cells[2].ch());
        assertEquals('2', cells[4].ch());
        assertTrue(cells[4].dot());
        assertEquals('5', cells[5].ch());
        assertFalse(cells[5].dot());
    }

    @Test
    public void keepsTheLastDigitsWhenTheValueIsTooLong() {
        SegmentDisplay.Cell[] cells = SegmentDisplay.cells("123456", 4);
        assertEquals('3', cells[0].ch());
        assertEquals('6', cells[3].ch());
    }

    @Test
    public void eightLightsEverySegmentAndMinusOnlyTheMiddle() {
        assertEquals("abcdefg", new SegmentDisplay.Cell('8', false).segments());
        assertEquals("g", new SegmentDisplay.Cell('-', false).segments());
        assertEquals("", new SegmentDisplay.Cell('x', false).segments());
    }
}
