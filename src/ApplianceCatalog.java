import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Typical power ratings of common household appliances, used to fill in the
 * wattage when a user picks a preset and to estimate older entries that were
 * saved before wattage was recorded.
 */
public final class ApplianceCatalog {

    /** Wattage used when nothing better is known. */
    public static final double DEFAULT_WATTS = 100;

    /** A preset: display name and typical watts. */
    public record Preset(String name, double watts) {
        @Override
        public String toString() {
            return name + " (" + BillCalculator.formatUnits(watts) + " W)";
        }
    }

    private static final Map<String, Double> PRESETS = new LinkedHashMap<>();

    static {
        PRESETS.put("Air conditioner", 1500.0);
        PRESETS.put("Ceiling fan", 75.0);
        PRESETS.put("Refrigerator", 150.0);
        PRESETS.put("Television", 100.0);
        PRESETS.put("LED bulb", 9.0);
        PRESETS.put("Tube light", 40.0);
        PRESETS.put("Water heater", 2000.0);
        PRESETS.put("Washing machine", 500.0);
        PRESETS.put("Microwave", 1200.0);
        PRESETS.put("Electric iron", 1000.0);
        PRESETS.put("Laptop", 60.0);
        PRESETS.put("Desktop computer", 200.0);
        PRESETS.put("Wi-Fi router", 10.0);
        PRESETS.put("Water pump", 750.0);
        PRESETS.put("Room heater", 1500.0);
        PRESETS.put("Air cooler", 200.0);
        PRESETS.put("Mixer grinder", 500.0);
        PRESETS.put("Induction cooktop", 1800.0);
    }

    /** Extra spellings people commonly type, mapped to a preset. */
    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("ac", "Air conditioner"),
            Map.entry("fan", "Ceiling fan"),
            Map.entry("fridge", "Refrigerator"),
            Map.entry("tv", "Television"),
            Map.entry("bulb", "LED bulb"),
            Map.entry("light", "LED bulb"),
            Map.entry("geyser", "Water heater"),
            Map.entry("heater", "Room heater"),
            Map.entry("iron", "Electric iron"),
            Map.entry("computer", "Desktop computer"),
            Map.entry("pc", "Desktop computer"),
            Map.entry("router", "Wi-Fi router"),
            Map.entry("wifi", "Wi-Fi router"),
            Map.entry("cooler", "Air cooler"),
            Map.entry("motor", "Water pump"),
            Map.entry("pump", "Water pump"),
            Map.entry("mixer", "Mixer grinder"),
            Map.entry("induction", "Induction cooktop"),
            Map.entry("oven", "Microwave"),
            Map.entry("washer", "Washing machine"));

    private ApplianceCatalog() {
    }

    public static List<Preset> presets() {
        List<Preset> list = new ArrayList<>();
        PRESETS.forEach((name, watts) -> list.add(new Preset(name, watts)));
        return Collections.unmodifiableList(list);
    }

    /**
     * Best guess at the wattage of an appliance from its name, for example
     * "Bedroom AC" gives 1500. Falls back to {@link #DEFAULT_WATTS}.
     */
    public static double guessWatts(String name) {
        if (name == null || name.isBlank()) {
            return DEFAULT_WATTS;
        }
        String n = name.trim().toLowerCase(Locale.ROOT);
        for (Map.Entry<String, Double> e : PRESETS.entrySet()) {
            if (n.contains(e.getKey().toLowerCase(Locale.ROOT))) {
                return e.getValue();
            }
        }
        for (String word : n.split("[^a-z0-9-]+")) {
            String preset = ALIASES.get(word.replace("-", ""));
            if (preset != null) {
                return PRESETS.get(preset);
            }
        }
        return DEFAULT_WATTS;
    }
}
