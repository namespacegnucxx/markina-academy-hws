package academy.ui;

import java.util.Scanner;

public class InputProvider {
    private final Scanner scanner;

    public InputProvider() {
        this.scanner = new Scanner(System.in);
    }

    public String getLine() {
        return scanner.nextLine();
    }
}
