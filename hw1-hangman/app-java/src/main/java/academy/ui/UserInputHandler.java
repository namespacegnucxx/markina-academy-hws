package academy.ui;

import academy.dictionary.WordRecord;
import academy.game.GameInterruptedException;
import academy.game.GameState;
import static academy.engine.Engine.QUIT;
import static academy.engine.Engine.QUIT_MESSAGE;

public class UserInputHandler {
    private final InputProvider inputProvider;
    private final OutputPrinter outputPrinter;
    private final WordRecord wordRecord;

    public UserInputHandler(InputProvider inputProvider, OutputPrinter outputPrinter, WordRecord wordRecord) {
        this.inputProvider = inputProvider;
        this.outputPrinter = outputPrinter;
        this.wordRecord = wordRecord;
    }

    private void print(String output) {
        outputPrinter.print(output);
    }

    private String getLine() {
        return inputProvider.getLine();
    }

    public char getUserInputLetter(GameState state) {
        while (true) {
            print("Type in a letter or [help] to get a hint! Type [quit] to exit.");
            String userInput = getLine();
            if (userInput == null) {
                throw new GameInterruptedException(state.getGuessedMask() + ";NEG");
            }
            userInput = userInput.toLowerCase();
            if (userInput.equals(QUIT)) {
                throw new GameInterruptedException(QUIT_MESSAGE);
            }
            if (userInput.equals("help")) {
                print(wordRecord.definition());
                continue;
            }
            if (userInput.matches("\\p{L}")) {
                char userChar = userInput.charAt(0);
                if (state.usedLetter(userChar)) {
                    print("This letter has already been used. Try again!");
                } else {
                    return userChar;
                }
            } else {
                print("Invalid input. Try again!");
            }
        }
    }
}
