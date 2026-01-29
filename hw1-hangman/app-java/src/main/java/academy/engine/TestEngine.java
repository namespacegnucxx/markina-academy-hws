package academy.engine;

import academy.dictionary.WordRecord;
import academy.game.GameState;
import academy.ui.InputProvider;
import academy.ui.OutputPrinter;

public class TestEngine extends Engine {
    private final String userGuesses;

    public TestEngine(String secretWord, String userGuesses) {
        this(secretWord, userGuesses,
            new InputProvider() {
                private int iterator = 0;

                @Override
                public String getLine() {
                    if (iterator >= userGuesses.length()) {
                        return null;
                    }
                    return String.valueOf(userGuesses.charAt(iterator++)).toLowerCase();
                }
            },
            new OutputPrinter() {
                @Override
                public void print(String output) {
                }
            }
        );
    }

    public TestEngine(String secretWord,
                      String userGuesses,
                      InputProvider inputProvider,
                      OutputPrinter outputPrinter) {
        super(inputProvider, outputPrinter);
        this.userGuesses = userGuesses;
        this.wordRecord = new WordRecord(secretWord, "");
    }

    @Override
    public String play() {
        if (wordRecord.word().length() != userGuesses.length()) {
            return "Incorrect testing input";
        }
        GameState state = new GameState(getMaximumTries(), wordRecord.word());
        return emulateGame(state);
    }

    private int getMaximumTries() {
        return (int) userGuesses.chars()
            .filter(Character::isLetter)
            .map(Character::toLowerCase)
            .distinct()
            .count();
    }
}
