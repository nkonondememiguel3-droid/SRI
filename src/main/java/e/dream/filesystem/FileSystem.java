package e.dream.filesystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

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

}