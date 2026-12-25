package hospital.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/** Reads validated values from the console and asks again until the input is acceptable. */
public class InputReader {
    private final Scanner scanner;
    private final PrintStream out;

    public InputReader(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    /** Reads one trimmed line. Throws NoSuchElementException when the input has ended. */
    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        return scanner.nextLine().trim();
    }

    /** Reads a whole number between min and max. */
    public int readInt(String prompt, int min, int max) {
        return readInt(prompt, min, max, null);
    }

    /** As above, but an empty line gives the default value. A null default means input is required. */
    public int readInt(String prompt, int min, int max, Integer defaultValue) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && defaultValue != null) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Falls through to the shared message below.
            }
            out.println("Invalid input. Enter a whole number between " + min + " and " + max + ".");
        }
    }
}
