package academy.ui;

import academy.game.GameState;

public final class Visualiser {
    public static final String[] HANGMAN_PICS = {
        """
         \s
         \s
         \s
         \s
         \s
         \s
        =========""",
        """
         \s
              |
              |
              |
              |
              |
        =========""",
        """
          +---+
              |
              |
              |
              |
              |
        =========""",
        """
          +---+
          |   |
              |
              |
              |
              |
        =========""",

        """
          +---+
          |   |
          O   |
              |
              |
              |
        =========""",

        """
          +---+
          |   |
          O   |
          |   |
              |
              |
        =========""",

        """
          +---+
          |   |
          O   |
         /|   |
              |
              |
        =========""",

        """
          +---+
          |   |
          O   |
         /|\\  |
              |
              |
        =========""",

        """
          +---+
          |   |
          O   |
         /|\\  |
         /    |
              |
        =========""",

        """
          +---+
          |   |
          O   |
         /|\\  |
         / \\  |
              |
        ========="""
    };

    public static void visualise(GameState state, OutputPrinter outputPrinter) {
        int maxTries = state.getMaximumTries();
        int usedTries = state.getUsedTries();
        int picsPerTry = (HANGMAN_PICS.length - 1) / (maxTries + 1);
        int remainder = (HANGMAN_PICS.length - 1) % (maxTries + 1);
        int bigUsedTries = Math.min(remainder, usedTries);
        outputPrinter.print(HANGMAN_PICS[usedTries * picsPerTry + bigUsedTries]);
        outputPrinter.print(state.getGuessedMask());
    }
}
