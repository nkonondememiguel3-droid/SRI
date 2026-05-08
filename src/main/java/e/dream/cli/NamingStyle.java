package e.dream.cli;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Controls how the prefix is joined to an existing symbol name.
 *
 * <pre>
 * PRESERVE  — detect style from the symbol and match it   (default)
 * CAMEL     — userService  → prefixUserService
 * PASCAL    — UserService  → PrefixUserService
 * SNAKE     — user_service → prefix_user_service
 * SCREAMING — USER_SERVICE → PREFIX_USER_SERVICE
 * </pre>
 */
public enum NamingStyle {
    PRESERVE,
    CAMEL,
    PASCAL,
    SNAKE,
    SCREAMING;

    /**
     * Case-insensitive parse from a CLI string value.
     *
     * @throws IllegalArgumentException for unknown values
     */
    public static NamingStyle fromString(String value) {
        for (NamingStyle s : values()) {
            if (s.name().equalsIgnoreCase(value)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown naming style: " + value);
    }

    /** Returns a human-readable list of valid values for error messages. */
    public static String validValues() {
        return Arrays.stream(values())
                .map(s -> s.name().toLowerCase())
                .collect(Collectors.joining(", "));
    }

    /**
     * Applies this style to join {@code prefix} with {@code symbol}.
     *
     * <p>When {@code PRESERVE}, the style is auto-detected from the symbol.
     */
    public String apply(String prefix, String symbol) {
        NamingStyle effective = (this == PRESERVE) ? detect(symbol) : this;
        return switch (effective) {
            case PASCAL    -> capitalise(prefix) + capitalise(symbol);
            case CAMEL     -> prefix.toLowerCase()
                    + Character.toUpperCase(symbol.charAt(0))
                    + symbol.substring(1);
            case SNAKE     -> prefix.toLowerCase() + "_" + symbol.toLowerCase();
            case SCREAMING -> prefix.toUpperCase() + "_" + symbol.toUpperCase();
            case PRESERVE  -> prefix + symbol; // fallback — should not reach here
        };
    }

    /** Best-effort style detection from a symbol name. */
    private static NamingStyle detect(String symbol) {
        if (symbol.contains("_")) {
            return symbol.equals(symbol.toUpperCase()) ? SCREAMING : SNAKE;
        }
        return Character.isUpperCase(symbol.charAt(0)) ? PASCAL : CAMEL;
    }

    private static String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
