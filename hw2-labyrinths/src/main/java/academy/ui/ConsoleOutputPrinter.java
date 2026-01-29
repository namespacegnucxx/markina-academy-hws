package academy.ui;

/** ConsoleOutputPrinter - prints messages to standard console output. */
public class ConsoleOutputPrinter implements OutputPrinter {
    @Override
    public void println(String message) {
        System.out.println(message);
    }
}
