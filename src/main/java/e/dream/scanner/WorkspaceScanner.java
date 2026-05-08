//package e.dream.scanner;
//
//import java.io.IOException;
//import java.nio.file.*;
//import java.nio.file.attribute.BasicFileAttributes;
//import java.util.*;
//import java.util.function.Predicate;
//import java.util.stream.Collectors;
//
///**
// * Recursively scans a Flutter/Dart project workspace and collects every
// * {@code .dart} source file that should be subject to semantic renaming.
// *
// * <h3>Included source roots</h3>
// * <ul>
// *   <li>{@code lib/}</li>
// *   <li>{@code test/}</li>
// *   <li>{@code bin/}</li>
// *   <li>{@code integration_test/}</li>
// * </ul>
// *
// * <h3>Always excluded</h3>
// * <ul>
// *   <li>{@code build/} — compiled output</li>
// *   <li>{@code .dart_tool/} — analyzer cache and pub artefacts</li>
// *   <li>{@code .idea/}, {@code .vscode/} — IDE metadata</li>
// *   <li>{@code *.g.dart} — generated code (json_serializable, etc.)</li>
// *   <li>{@code *.freezed.dart} — generated code (freezed package)</li>
// *   <li>{@code *.mocks.dart} — generated code (mockito)</li>
// * </ul>
// */
//public class WorkspaceScanner {
//
//    // ── source roots to descend into ─────────────────────────────────────────
//
//    private static final Set<String> SOURCE_ROOTS = Set.of(
//            "lib", "test", "bin", "integration_test"
//    );
//
//    // ── directory names that must never be traversed ─────────────────────────
//
//    private static final Set<String> EXCLUDED_DIRS = Set.of(
//            "build",
//            ".dart_tool",
//            ".pub",
//            ".idea",
//            ".vscode",
//            ".git"
//    );
//
//    // ── file-name suffixes that indicate generated code ───────────────────────
//
//    private static final List<String> GENERATED_SUFFIXES = List.of(
//            ".g.dart",
//            ".freezed.dart",
//            ".mocks.dart",
//            ".gr.dart",       // auto_route
//            ".config.dart"    // injectable
//    );
//
//    // ── instance state ────────────────────────────────────────────────────────
//
//    private final Path projectRoot;
//
//    /** Extra per-instance directory exclusions supplied by the caller. */
//    private final Set<String> extraExcludedDirs;
//
//    /** Extra per-instance generated-file suffix exclusions. */
//    private final List<String> extraGeneratedSuffixes;
//
//    // ── construction ─────────────────────────────────────────────────────────
//
//    private WorkspaceScanner(Builder builder) {
//        this.projectRoot          = builder.projectRoot;
//        this.extraExcludedDirs    = Collections.unmodifiableSet(builder.extraExcludedDirs);
//        this.extraGeneratedSuffixes = Collections.unmodifiableList(builder.extraGeneratedSuffixes);
//    }
//
//    /** Quick constructor for the common case — no extra exclusions. */
//    public WorkspaceScanner(Path projectRoot) {
//        this(new Builder(projectRoot).build());
//    }
//
//    // ── public API ────────────────────────────────────────────────────────────
//
//    /**
//     * Walks the workspace and returns every non-generated {@code .dart} file
//     * found under the configured source roots.
//     *
//     * <p>The returned list is sorted by path for deterministic ordering.
//     *
//     * @return immutable, sorted list of absolute, normalised {@link Path}s
//     * @throws IOException          if a directory cannot be read
//     * @throws IllegalStateException if {@code projectRoot} is not a Dart project
//     */
//    public List<Path> collectSourceFiles() throws IOException {
//        validateProjectRoot();
//
//        List<Path> result = new ArrayList<>();
//
//        for (String root : SOURCE_ROOTS) {
//            Path sourceRoot = projectRoot.resolve(root);
//            if (!Files.isDirectory(sourceRoot)) {
//                continue; // source root is optional — skip silently
//            }
//            Files.walkFileTree(sourceRoot, new DartFileVisitor(result));
//        }
//
//        result.sort(Comparator.naturalOrder());
//        return Collections.unmodifiableList(result);
//    }
//
//    /**
//     * Returns a {@link ScanResult} that additionally reports how many files
//     * were skipped and why — useful for dry-run output.
//     */
//    public ScanResult scan() throws IOException {
//        validateProjectRoot();
//
//        List<Path> accepted  = new ArrayList<>();
//        List<Path> skipped   = new ArrayList<>();
//
//        for (String root : SOURCE_ROOTS) {
//            Path sourceRoot = projectRoot.resolve(root);
//            if (!Files.isDirectory(sourceRoot)) continue;
//
//            Files.walkFileTree(sourceRoot, new DetailedVisitor(accepted, skipped));
//        }
//
//        accepted.sort(Comparator.naturalOrder());
//        skipped.sort(Comparator.naturalOrder());
//        return new ScanResult(
//                Collections.unmodifiableList(accepted),
//                Collections.unmodifiableList(skipped),
//                projectRoot
//        );
//    }
//
//    // ── project root validation ───────────────────────────────────────────────
//
//    /**
//     * Confirms that {@code projectRoot} is a directory containing
//     * {@code pubspec.yaml}.
//     */
//    public void validateProjectRoot() {
//        if (!Files.isDirectory(projectRoot)) {
//            throw new IllegalStateException(
//                    "Project root does not exist or is not a directory: " + projectRoot);
//        }
//        if (!Files.exists(projectRoot.resolve("pubspec.yaml"))) {
//            throw new IllegalStateException(
//                    "Not a Dart/Flutter project — pubspec.yaml not found in: " + projectRoot);
//        }
//    }
//
//    // ── exclusion predicates ──────────────────────────────────────────────────
//
//    private boolean isExcludedDir(Path dir) {
//        String name = dir.getFileName().toString();
//        return EXCLUDED_DIRS.contains(name) || extraExcludedDirs.contains(name);
//    }
//
//    private boolean isGeneratedFile(Path file) {
//        String name = file.getFileName().toString();
//        for (String suffix : GENERATED_SUFFIXES) {
//            if (name.endsWith(suffix)) return true;
//        }
//        for (String suffix : extraGeneratedSuffixes) {
//            if (name.endsWith(suffix)) return true;
//        }
//        return false;
//    }
//
//    private static boolean isDartFile(Path file) {
//        return file.getFileName().toString().endsWith(".dart");
//    }
//
//    // ── file tree visitors ────────────────────────────────────────────────────
//
//    /** Collects accepted files only. */
//    private class DartFileVisitor extends SimpleFileVisitor<Path> {
//
//        private final List<Path> sink;
//
//        DartFileVisitor(List<Path> sink) { this.sink = sink; }
//
//        @Override
//        public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
//            if (isExcludedDir(dir)) return FileVisitResult.SKIP_SUBTREE;
//            return FileVisitResult.CONTINUE;
//        }
//
//        @Override
//        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
//            if (isDartFile(file) && !isGeneratedFile(file)) {
//                sink.add(file.toAbsolutePath().normalize());
//            }
//            return FileVisitResult.CONTINUE;
//        }
//
//        @Override
//        public FileVisitResult visitFileFailed(Path file, IOException exc) {
//            System.err.println("[scanner] WARNING: cannot read " + file + " — " + exc.getMessage());
//            return FileVisitResult.CONTINUE;
//        }
//    }
//
//    /** Collects accepted and skipped files separately. */
//    private class DetailedVisitor extends SimpleFileVisitor<Path> {
//
//        private final List<Path> accepted;
//        private final List<Path> skipped;
//
//        DetailedVisitor(List<Path> accepted, List<Path> skipped) {
//            this.accepted = accepted;
//            this.skipped  = skipped;
//        }
//
//        @Override
//        public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
//            if (isExcludedDir(dir)) return FileVisitResult.SKIP_SUBTREE;
//            return FileVisitResult.CONTINUE;
//        }
//
//        @Override
//        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
//            if (!isDartFile(file)) return FileVisitResult.CONTINUE;
//
//            Path normal = file.toAbsolutePath().normalize();
//            if (isGeneratedFile(file)) {
//                skipped.add(normal);
//            } else {
//                accepted.add(normal);
//            }
//            return FileVisitResult.CONTINUE;
//        }
//
//        @Override
//        public FileVisitResult visitFileFailed(Path file, IOException exc) {
//            System.err.println("[scanner] WARNING: cannot read " + file + " — " + exc.getMessage());
//            return FileVisitResult.CONTINUE;
//        }
//    }
//
//    // ── result type ───────────────────────────────────────────────────────────
//
//    /**
//     * Immutable result from {@link WorkspaceScanner#scan()}.
//     */
//    public record ScanResult(
//            List<Path> acceptedFiles,
//            List<Path> skippedFiles,
//            Path projectRoot
//    ) {
//        /** Total dart files seen (accepted + skipped). */
//        public int totalDartFiles() {
//            return acceptedFiles.size() + skippedFiles.size();
//        }
//
//        /** Prints a human-readable summary to stdout. */
//        public void printSummary() {
//            System.out.printf(
//                    "[scanner] Project : %s%n"
//                            + "[scanner] Accepted: %d dart file(s)%n"
//                            + "[scanner] Skipped : %d generated file(s)%n",
//                    projectRoot, acceptedFiles.size(), skippedFiles.size()
//            );
//        }
//
//        /** Prints every accepted file path. */
//        public void printAccepted() {
//            acceptedFiles.forEach(p -> System.out.println("  + " + p));
//        }
//
//        /** Prints every skipped file path. */
//        public void printSkipped() {
//            skippedFiles.forEach(p -> System.out.println("  - " + p + "  (generated)"));
//        }
//    }
//
//    // ── builder ───────────────────────────────────────────────────────────────
//
//    public static final class Builder {
//
//        private final Path projectRoot;
//        private final Set<String>  extraExcludedDirs    = new LinkedHashSet<>();
//        private final List<String> extraGeneratedSuffixes = new ArrayList<>();
//
//        public Builder(Path projectRoot) {
//            Objects.requireNonNull(projectRoot, "projectRoot must not be null");
//            this.projectRoot = projectRoot.toAbsolutePath().normalize();
//        }
//
//        /** Adds a directory name (not path) that should never be traversed. */
//        public Builder excludeDir(String dirName) {
//            extraExcludedDirs.add(dirName);
//            return this;
//        }
//
//        /** Adds a file-name suffix that marks a file as generated. */
//        public Builder excludeGeneratedSuffix(String suffix) {
//            extraGeneratedSuffixes.add(suffix);
//            return this;
//        }
//
//        public WorkspaceScanner build() {
//            return new WorkspaceScanner(this);
//        }
//    }
//}
