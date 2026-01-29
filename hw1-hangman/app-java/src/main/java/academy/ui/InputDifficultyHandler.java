package academy.ui;

import academy.game.GameInterruptedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import static academy.engine.Engine.QUIT;
import static academy.engine.Engine.QUIT_MESSAGE;

public final class InputDifficultyHandler {
    private static final Random RANDOM = new Random();

    public static String askDifficulty(String prompt, Set<String> validOptions, InputProvider inputProvider,
                                       OutputPrinter outputPrinter) {
        outputPrinter.print(prompt);
        String input = inputProvider.getLine();
        if (input == null) {
            throw new GameInterruptedException(QUIT_MESSAGE);
        }
        input = input.toLowerCase();

        if (input.equals(QUIT)) {
            return QUIT;
        }

        if (validOptions == null || validOptions.contains(input)) {
            return input;
        }

        List<String> options = new ArrayList<>(validOptions);
        return options.get(RANDOM.nextInt(options.size()));
    }
}
