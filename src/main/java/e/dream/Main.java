package e.dream;


import e.dream.cli.ArgParser;

/*
* This project aims to rename all identifiers as well as file and directory name in a project
* recursively.
* The targeted language for this
* */
public class Main {
    static void main(String[] args) {

        if ( ArgParser.arg_parse(args) ) {
            System.out.println("Parse succeeded");
        } else {
            System.err.println("Parse failed!");
        }

    }
}
