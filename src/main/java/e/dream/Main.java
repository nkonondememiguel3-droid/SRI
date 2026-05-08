package e.dream;

import e.dream.cli.ArgParser;
import e.dream.cli.NamingStyle;
import e.dream.filesystem.FileSystem;
//import e.dream.scanner.WorkspaceScanner;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Entry point for the Dart/Flutter semantic renamer.
 *
 * <p>Usage:
 * <pre>
 *   dart-renamer --project &lt;path&gt; --prefix &lt;prefix&gt; [--style &lt;style&gt;] [--dry-run]
 * </pre>
 *
 * <h3>Original bug fixed</h3>
 * {@code main} was package-private. Java requires the entry point to be
 * {@code public static void main(String[])}.
 */
public class Main {

    public static void main(String... args) {

        ArgParser parser = new ArgParser();
        if (!parser.parse(args)) {
            // parse() already printed the error and called System.exit(64)
            return;
        }

        String      projectPath = parser.getProject();
        String      prefix      = parser.getPrefix();
        NamingStyle style       = parser.getStyle();
        boolean     dryRun      = parser.isDryRun();

        System.out.printf("[renamer] Project : %s%n", projectPath);
        System.out.printf("[renamer] Prefix  : %s%n", prefix);
        System.out.printf("[renamer] Style   : %s%n", style.name().toLowerCase());
        System.out.printf("[renamer] Dry-run : %s%n", dryRun);

        FileSystem fs = new FileSystem(projectPath);
        if (!fs.checkLocation()) {
            System.err.printf(
                    "[renamer] ERROR: '%s' is not a valid Flutter/Dart project root "
                            + "(must exist, be a directory, and contain pubspec.yaml).%n",
                    projectPath);
            System.exit(1);
            return;
        }

        Path root = fs.getLocation().orElseThrow(
                () -> new IllegalStateException("getLocation() returned empty after checkLocation() passed."));

//        // ── 3. Scan workspace ───────────────────────────────────────────────
//        WorkspaceScanner scanner = new WorkspaceScanner(root);
//
//        WorkspaceScanner.ScanResult scanResult;
//        try {
//            scanResult = scanner.scan();
//        } catch (IOException e) {
//            System.err.println("[renamer] ERROR scanning workspace: " + e.getMessage());
//            System.exit(1);
//            return;
//        }
//
//        scanResult.printSummary();
//
//        if (dryRun) {
//            System.out.println("[renamer] Dry-run: files that WOULD be processed:");
//            scanResult.printAccepted();
//            System.out.println("[renamer] Dry-run: generated files that will be SKIPPED:");
//            scanResult.printSkipped();
//            System.out.println("[renamer] Dry-run complete. No files were modified.");
//            return;
//        }
//
//        List<Path> sourceFiles = scanResult.acceptedFiles();
//        if (sourceFiles.isEmpty()) {
//            System.out.println("[renamer] No source files found. Nothing to do.");
//            return;
//        }
//
//        // ── 4. Hand off to LSP rename orchestrator (Phase 2) ───────────────
//        System.out.printf("[renamer] Handing %d file(s) to the LSP rename engine...%n",
//                sourceFiles.size());
//
//        // TODO (Phase 2): initialise DartLspClient, open all files, collect
//        //                 symbols, plan renames, execute via textDocument/rename,
//        //                 apply edits atomically.
//        System.out.println("[renamer] LSP rename engine not yet implemented (Phase 2).");
    }
}
