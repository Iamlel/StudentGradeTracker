package tracker.io;

import java.util.Scanner;

// every method reads a whole line and keeps asking until the input is valid,
// so typing letters where a number goes can't crash the program like nextInt() did
public class InputHelper {
    public static final int MAX_NAME_LENGTH = 20;

    private Scanner scanner;

    // when test input comes from a file, the typed text doesn't show
    // up in the output, so -Decho=true prints it back for the tests
    private boolean echo;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
        this.echo = Boolean.getBoolean("echo");
    }

    public String readLine(String prompt) {
        System.out.print(prompt);

        // ends the program cleanly if there's no more input
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("No more input. Exiting.");
            System.exit(0);
        }

        String line = scanner.nextLine().trim();
        if (echo) {
            System.out.println(line);
        }

        return line;
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);

            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Error: please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a whole number. Please try again.");
            }
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            String line = readLine(prompt);

            try {
                double value = Double.parseDouble(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Error: " + line + " is not between " + (int) min
                        + " and " + (int) max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a number. Please try again.");
            }
        }
    }

    // a blank line uses defaultName. commas aren't allowed because
    // the save file uses commas to separate each part of a grade
    public String readName(String prompt, String defaultName) {
        while (true) {
            String line = readLine(prompt);

            if (line.isEmpty()) {
                return defaultName;
            } else if (line.contains(",")) {
                System.out.println("  Error: names can't contain commas. Please try again.");
            } else if (line.length() > MAX_NAME_LENGTH) {
                System.out.println("  Error: please keep the name to " + MAX_NAME_LENGTH
                        + " characters or fewer.");
            } else {
                return line;
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt).toLowerCase();

            if (line.equals("y") || line.equals("yes")) {
                return true;
            } else if (line.equals("n") || line.equals("no")) {
                return false;
            }

            System.out.println("  Error: please answer y or n.");
        }
    }
}
