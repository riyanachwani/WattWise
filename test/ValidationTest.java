import static org.junit.Assert.*;

import org.junit.Test;

public class ValidationTest {

    @Test
    public void acceptsNormalName() {
        assertNull(Validation.name("Riya"));
    }

    @Test
    public void rejectsBlankOrTooLongName() {
        assertNotNull(Validation.name("   "));
        assertNotNull(Validation.name("x".repeat(Validation.MAX_NAME_LENGTH + 1)));
    }

    @Test
    public void checksEmailFormat() {
        assertNull(Validation.email("user@example.com"));
        assertNull(Validation.email("  first.last+tag@mail.co.in "));
        assertNotNull(Validation.email(""));
        assertNotNull(Validation.email("not-an-email"));
        assertNotNull(Validation.email("a@b"));
        assertNotNull(Validation.email("a b@example.com"));
    }

    @Test
    public void checksPasswordRules() {
        assertNull(Validation.password("secret1"));
        assertNotNull(Validation.password(""));
        assertNotNull(Validation.password("abc"));
        assertNotNull(Validation.password(" secret1"));
    }

    @Test
    public void checksPasswordsMatch() {
        assertNull(Validation.passwordsMatch("secret1", "secret1"));
        assertNotNull(Validation.passwordsMatch("secret1", "secret2"));
        assertNotNull(Validation.passwordsMatch("secret1", ""));
    }

    @Test
    public void dailyHoursMustBeBetweenZeroAndTwentyFour() {
        assertNull(Validation.dailyHours("2.5"));
        assertNull(Validation.dailyHours("24"));
        assertNotNull(Validation.dailyHours("0"));
        assertNotNull(Validation.dailyHours("25"));
        assertNotNull(Validation.dailyHours("-1"));
        assertNotNull(Validation.dailyHours("two"));
        assertNotNull(Validation.dailyHours(""));
    }

    @Test
    public void unitsMustBePositiveNumbers() {
        assertNull(Validation.units("120"));
        assertNull(Validation.units("85.5"));
        assertNotNull(Validation.units("0"));
        assertNotNull(Validation.units("abc"));
        assertNotNull(Validation.units("1e9"));
    }

    @Test
    public void amountMayBeZeroButNotNegative() {
        assertNull(Validation.amount("0"));
        assertNull(Validation.amount("500"));
        assertNotNull(Validation.amount("-10"));
        assertNotNull(Validation.amount("ten"));
    }

    @Test
    public void parseNumberHandlesBadInput() {
        assertEquals(12.5, Validation.parseNumber(" 12.5 "), 0.0001);
        assertNull(Validation.parseNumber(null));
        assertNull(Validation.parseNumber("NaN"));
        assertNull(Validation.parseNumber("Infinity"));
        assertNull(Validation.parseNumber("1,000"));
    }

    @Test
    public void firstErrorReturnsEarliestProblem() {
        assertNull(Validation.firstError(null, null));
        assertEquals("a", Validation.firstError(null, "a", "b"));
    }

    @Test
    public void wattsMustBeAPositiveNumberWithinRange() {
        assertNull(Validation.watts("75"));
        assertNull(Validation.watts(" 1500.5 "));
        assertNotNull(Validation.watts(""));
        assertNotNull(Validation.watts("abc"));
        assertNotNull(Validation.watts("0"));
        assertNotNull(Validation.watts("-10"));
        assertNotNull(Validation.watts("50001"));
    }
}
