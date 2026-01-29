package academy.engine;

import academy.game.GameInterruptedException;
import academy.game.GameState;
import academy.ui.InputProvider;
import academy.ui.OutputPrinter;
import academy.dictionary.WordRecord;
import academy.ui.UserInputHandler;
import academy.ui.Visualiser;

public abstract class Engine {
    public static final String QUIT_MESSAGE = "Game cancelled by user.";
    public static final String QUIT = "quit";
    protected WordRecord wordRecord;
    protected final InputProvider inputProvider;
    protected final OutputPrinter outputPrinter;

    public Engine(InputProvider inputProvider, OutputPrinter outputPrinter) {
        this.inputProvider = inputProvider;
        this.outputPrinter = outputPrinter;
    }

    public abstract String play();

    protected void print(String output) {
        outputPrinter.print(output);
    }

    public String emulateGame(GameState state) {
        UserInputHandler inputHandler = new UserInputHandler(inputProvider, outputPrinter, wordRecord);

        while (true) {
            Visualiser.visualise(state, outputPrinter);
            if (state.haveWon()) {
                print("Congratulations, you won!");
                return state.getGuessedMask() + ";POS";
            }
            if (state.haveLost()) {
                print("Unfortunately, you lost :(");
                print("The answer was " + state.getSecretWord());
                return state.getGuessedMask() + ";NEG";
            }
            try {
                char userChar = inputHandler.getUserInputLetter(state);
                state.update(userChar);
            } catch (GameInterruptedException e) {
                return e.getResult();
            }
        }
    }
}
