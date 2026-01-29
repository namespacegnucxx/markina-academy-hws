package academy.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * MockOutputPrinter - collects printed lines in memory for testing purposes.
 *
 * <p>Useful in unit tests to verify the output of commands or application logic without writing to the console.
 */
public class MockOutputPrinter implements OutputPrinter {
    private final List<String> lines = new ArrayList<>();

    /** Store the message in memory instead of printing to console. */
    @Override
    public void println(String message) {
        lines.add(message);
    }

    /** Get all collected lines as a single string with line breaks. */
    public String getLines() {
        return String.join("\n", lines);
    }
}
