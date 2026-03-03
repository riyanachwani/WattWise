import java.util.regex.Pattern;

/**
 * Input checks shared by the WattWise screens. Each check returns an error
 * message ready to show the user, or null when the value is fine.
 */
public final class Validation {

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 150;
    public static final double MAX_DAILY_HOURS = 24.0;
    public static final double MAX_UNITS = 100_000.0;
    public static final double MAX_WATTS = 50_000.0;

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validation() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String name(String value) {
        if (isBlank(value)) {
            return "Please enter your name.";
        }
        if (value.trim().length() > MAX_NAME_LENGTH) {
            return "Name can be at most " + MAX_NAME_LENGTH + " characters.";
        }
        return null;
    }

    public static String email(String value) {
        if (isBlank(value)) {
            return "Please enter your email.";
        }
        String v = value.trim();
        if (v.length() > MAX_EMAIL_LENGTH || !EMAIL.matcher(v).matches()) {
            return "Please enter a valid email address, like name@example.com.";
        }
        return null;
    }

    public static String password(String value) {
        if (value == null || value.isEmpty()) {
            return "Please enter a password.";
        }
        if (value.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.";
        }
        if (!value.equals(value.trim())) {
            return "Password cannot start or end with a space.";
        }
        return null;
    }

    public static String passwordsMatch(String password, String confirm) {
        if (confirm == null || confirm.isEmpty()) {
            return "Please re-enter your password.";
        }
        return password != null && password.equals(confirm)
                ? null
                : "The two passwords do not match.";
    }

    public static String applianceName(String value) {
        if (isBlank(value)) {
            return "Please enter the appliance name.";
        }
        if (value.trim().length() > MAX_NAME_LENGTH) {
            return "Appliance name can be at most " + MAX_NAME_LENGTH + " characters.";
        }
        return null;
    }

    /** Hours an appliance runs per day: a number above 0 and up to 24. */
    public static String dailyHours(String value) {
        Double hours = parseNumber(value);
        if (hours == null) {
            return "Please enter the usage in hours as a number, like 2.5.";
        }
        if (hours <= 0 || hours > MAX_DAILY_HOURS) {
            return "Usage must be more than 0 and at most 24 hours a day.";
        }
        return null;
    }

    /** An appliance's power rating in watts: a number above 0 and up to 50,000. */
    public static String watts(String value) {
        Double watts = parseNumber(value);
        if (watts == null) {
            return "Please enter the appliance's power in watts, like 75.";
        }
        if (watts <= 0 || watts > MAX_WATTS) {
            return "Power must be more than 0 and at most 50000 watts.";
        }
        return null;
    }

    /** Units read from the electricity meter: a number above 0. */
    public static String units(String value) {
        Double units = parseNumber(value);
        if (units == null) {
            return "Please enter the units from your meter as a number.";
        }
        if (units <= 0 || units > MAX_UNITS) {
            return "Units must be more than 0 and at most 100000.";
        }
        return null;
    }

    /** A target bill amount: zero or more. */
    public static String amount(String value) {
        Double amount = parseNumber(value);
        if (amount == null) {
            return "Please enter the desired bill as a number.";
        }
        if (amount < 0) {
            return "The desired bill cannot be negative.";
        }
        return null;
    }

    /** Parses a decimal number, returning null for blank or invalid text. */
    public static Double parseNumber(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            double d = Double.parseDouble(value.trim());
            return Double.isFinite(d) ? d : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Returns the first non-null error, or null if all checks passed. */
    public static String firstError(String... errors) {
        for (String error : errors) {
            if (error != null) {
                return error;
            }
        }
        return null;
    }
}
