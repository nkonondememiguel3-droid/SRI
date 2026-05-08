package e.dream.filesystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Validates and resolves the Flutter/Dart project root directory.
 *
 * <p>The project root must exist and be a directory. Existence of a
 * {@code pubspec.yaml} file is additionally checked to confirm the path
 * really points at a Dart/Flutter project rather than an arbitrary folder.
 */
public class FileSystem {

    private final String location;

    public FileSystem(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Project location must not be null or blank.");
        }
        this.location = location;
    }

    /**
     * Returns {@code true} when the configured path exists, is a directory,
     * and contains a {@code pubspec.yaml} (confirming it is a Dart project).
     */
    public boolean checkLocation() {
        Path root = Paths.get(location);
        return Files.exists(root)
                && Files.isDirectory(root)
                && Files.exists(root.resolve("pubspec.yaml"));
    }

    /**
     * Returns the resolved {@link Path} when the location is valid.
     *
     * @return an {@link Optional} containing the path, or empty if invalid.
     */
    public Optional<Path> getLocation() {
        if (checkLocation()) {
            return Optional.of(Paths.get(location).toAbsolutePath().normalize());
        }
        return Optional.empty();
    }

    /**
     * Convenience: returns the raw location string supplied at construction.
     */
    public String getRawLocation() {
        return location;
    }

    /** @deprecated Use {@link #checkLocation()} */
    @Deprecated
    public boolean check_location() {
        return checkLocation();
    }

    /** @deprecated Use {@link #getLocation()} */
    @Deprecated
    public Optional<Path> get_location() {
        return getLocation();
    }
}