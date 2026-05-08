package e.dream.cli;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ArgParser {

    public static final String FLAG_PROJECT  = "--project";
    public static final String FLAG_PREFIX   = "--prefix";
    public static final String FLAG_STYLE    = "--style";
    public static final String FLAG_DRY_RUN  = "--dry-run";

    /** Flags that take a value argument immediately after them. */
    private static final Set<String> VALUE_FLAGS = Set.of(
            FLAG_PROJECT, FLAG_PREFIX, FLAG_STYLE
    );

    /** Flags that stand alone (no value). */
    private static final Set<String> BOOL_FLAGS = Set.of(FLAG_DRY_RUN);

    /** Flags that must be present for a valid invocation. */
    private static final Set<String> REQUIRED_FLAGS = Set.of(
            FLAG_PROJECT, FLAG_PREFIX
    );

    private final Map<String, String> parsedValues = new HashMap<>();
    private boolean dryRun = false;
    private boolean parsed = false;

    /**
     * Parses {@code args} into this instance.
     *
     * @param args the raw command-line token array
     * @return {@code true} on success; exits the JVM with code 64 on any error
     *         (EX_USAGE — consistent with BSD sysexits.h convention).
     */
    public boolean parse(String[] args) {
        if (args == null) {
            return fail("Arguments array is null.");
        }
        if (args.length == 0) {
            return fail("No arguments provided.\n" + usage());
        }

        int i = 0;
        while (i < args.length) {
            String token = args[i];

            if (BOOL_FLAGS.contains(token)) {
                if (token.equals(FLAG_DRY_RUN)) {
                    dryRun = true;
                }
                i++;

            } else if (VALUE_FLAGS.contains(token)) {
                if (i + 1 >= args.length) {
                    return fail("Flag '" + token + "' requires a value but none was supplied.");
                }
                String value = args[i + 1];
                if (value.startsWith("--")) {
                    return fail("Flag '" + token + "' requires a value, but got another flag: '" + value + "'.");
                }
                parsedValues.put(token, value);
                i += 2;

            } else {
                return fail("Unknown flag: '" + token + "'.\n" + usage());
            }
        }

        // Validate required flags
        for (String required : REQUIRED_FLAGS) {
            if (!parsedValues.containsKey(required)) {
                return fail("Required flag '" + required + "' is missing.\n" + usage());
            }
        }

        // Validate --prefix is not blank
        String prefix = parsedValues.get(FLAG_PREFIX);
        if (prefix == null || prefix.isBlank()) {
            return fail("--prefix value must not be blank.");
        }

        // Validate --style if supplied
        if (parsedValues.containsKey(FLAG_STYLE)) {
            try {
                NamingStyle.fromString(parsedValues.get(FLAG_STYLE));
            } catch (IllegalArgumentException e) {
                return fail("Invalid --style value: '" + parsedValues.get(FLAG_STYLE) + "'. "
                        + "Valid values: " + NamingStyle.validValues());
            }
        }

        parsed = true;
        return true;
    }

    /**
     * Returns the value for a flag, or empty if absent.
     *
     * @throws IllegalStateException if {@link #parse} has not been called yet.
     */
    public Optional<String> getValue(String flag) {
        requireParsed();
        return Optional.ofNullable(parsedValues.get(flag));
    }

    /** Convenience: returns the required {@code --project} path. */
    public String getProject() {
        return getValue(FLAG_PROJECT).orElseThrow(
                () -> new IllegalStateException("--project was not parsed."));
    }

    /** Convenience: returns the required {@code --prefix} value. */
    public String getPrefix() {
        return getValue(FLAG_PREFIX).orElseThrow(
                () -> new IllegalStateException("--prefix was not parsed."));
    }

    /**
     * Returns the {@code --style} value, defaulting to {@link NamingStyle#PRESERVE}
     * when the flag was not supplied.
     */
    public NamingStyle getStyle() {
        return getValue(FLAG_STYLE)
                .map(NamingStyle::fromString)
                .orElse(NamingStyle.PRESERVE);
    }

    /** Returns {@code true} when {@code --dry-run} was present. */
    public boolean isDryRun() {
        requireParsed();
        return dryRun;
    }

    private void requireParsed() {
        if (!parsed) {
            throw new IllegalStateException("parse() must be called before reading values.");
        }
    }

    private boolean fail(String message) {
        System.err.println("[dart-renamer] ERROR: " + message);
        System.exit(64);
        return false; // unreachable — kept for compiler
    }

    private static String usage() {
        return "Usage: dart-renamer --project <path> --prefix <prefix> [--style <style>] [--dry-run]\n"
                + "  --project  Path to the Flutter/Dart project root\n"
                + "  --prefix   Prefix to prepend to every renamed symbol\n"
                + "  --style    Naming style: preserve | camel | pascal | snake | screaming  (default: preserve)\n"
                + "  --dry-run  Print planned renames without writing any files";
    }
}
