package e.dream.cli;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ArgParser {

    private String[] arguments;
    private static Map<String, String> arg_parser_structure = new HashMap<>();
    private static boolean run_dry;

    public ArgParser() {
        arg_parser_structure = new HashMap<>();
        run_dry = false;
    }

    public Optional<String> get_value(String key) {
        return Optional.ofNullable(arg_parser_structure.get(key));
    }

    public static boolean arg_parse(String[] args) {

        if (args == null) {
            System.err.println("Arguments are null");
            System.exit(64);
            return false;
        }

        if (args.length == 0) {
            System.err.println("Arguments list is empty.");
            System.exit(64);
            return false;
        }

        if (args.length < 4 || args.length > 5) {
            System.err.println("Arguments count not ok. Argument count is: " + args.length);
            System.exit(64);
            return false;
        }

        for (int arg_idx = 0; arg_idx < 4; arg_idx += 2) {

            // TODO: should add some sanity checks here ...

            System.out.printf("arg_idx : %s; arg_idx + 1: %s\n", args[arg_idx], args[arg_idx + 1]);
            arg_parser_structure.put(args[arg_idx], args[arg_idx + 1]);

        }

        if (args.length == 5) {
            run_dry = true;
        }

        return true;
    }
}
