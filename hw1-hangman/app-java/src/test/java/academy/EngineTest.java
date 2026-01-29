package academy;

import static academy.engine.Engine.QUIT;
import static academy.engine.Engine.QUIT_MESSAGE;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.dictionary.Dictionary;
import academy.dictionary.WordRecord;
import academy.engine.InteractiveEngine;
import academy.engine.TestEngine;
import academy.game.GameInterruptedException;
import academy.game.GameState;
import academy.ui.InputDifficultyHandler;
import academy.ui.InputProvider;
import academy.ui.OutputPrinter;
import academy.ui.UserInputHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class EngineTest {
    private static final String TEST_WORD = "test";
    private static final String TEST_DEFINITION = "definition";
    private static final String TEST_SECRET_WORD = "programming";
    private static final String QUIT_COMMAND = "quit";
    private static final String HELP_COMMAND = "help";
    private static final String ALREADY_USED_MESSAGE = "This letter has already been used. Try again!";
    private static final String INVALID_INPUT_MESSAGE = "Invalid input. Try again!";
    private static final String INCORRECT_TESTING_INPUT = "Incorrect testing input";
    private static final int DEFAULT_MAX_ATTEMPTS = 6;
    private static final Set<String> VALID_DIFFICULTIES = Set.of("easy", "medium", "hard");
    private static final String WRONG_LETTERS = "qwertyuiop";

    OutputPrinter silentOutput = new OutputPrinter() {
        @Override
        public void print(String output) {

        }
    };

    @Test
    void update_shouldRevealCorrectLettersWithoutIncreasingTries() {
        // Arrange
        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_SECRET_WORD);

        // Act & Assert
        state.update('p');
        assertThat(state.getGuessedMask()).isEqualTo("p**********");
        assertThat(state.getUsedTries()).isEqualTo(0);

        state.update('r');
        assertThat(state.getGuessedMask()).isEqualTo("pr**r******");
        assertThat(state.getUsedTries()).isEqualTo(0);

        state.update('o');
        assertThat(state.getGuessedMask()).isEqualTo("pro*r******");
        assertThat(state.getUsedTries()).isEqualTo(0);

        state.update('g');
        assertThat(state.getGuessedMask()).isEqualTo("progr*****g");
        assertThat(state.getUsedTries()).isEqualTo(0);
    }

    @Test
    void update_shouldIncreaseTriesForIncorrectLetters() {
        // Arrange
        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_SECRET_WORD);

        // Act & Assert
        state.update('x');
        assertThat(state.getGuessedMask()).isEqualTo("***********");
        assertThat(state.getUsedTries()).isEqualTo(1);

        state.update('в');
        assertThat(state.getGuessedMask()).isEqualTo("***********");
        assertThat(state.getUsedTries()).isEqualTo(2);
    }

    @Test
    void getUserInputLetter_shouldReturnCorrectLettersIgnoringCase() {
        // Arrange
        String[] simulatedInput = {"a", "B", "Г", "и"};
        InputProvider fakeInput = new InputProvider() {
            private int index = 0;

            @Override
            public String getLine() {
                if (index >= simulatedInput.length) return null;
                return simulatedInput[index++];
            }
        };

        WordRecord dummyWord = new WordRecord(TEST_WORD, TEST_DEFINITION);
        UserInputHandler inputHandler = new UserInputHandler(fakeInput, silentOutput, dummyWord);

        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_WORD);

        // Act & Assert
        assertThat(inputHandler.getUserInputLetter(state)).isEqualTo('a');
        assertThat(inputHandler.getUserInputLetter(state)).isEqualTo('b');
        assertThat(inputHandler.getUserInputLetter(state)).isEqualTo('г');
        assertThat(inputHandler.getUserInputLetter(state)).isEqualTo('и');
    }

    @Test
    void getUserInputLetter_shouldRejectUsedLetter() {
        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_WORD);
        WordRecord word = new WordRecord(TEST_WORD, TEST_DEFINITION);

        InputProvider provider = new InputProvider() {
            private int index = 0;
            private final String[] lines = {"t", "e"};

            @Override
            public String getLine() {
                return lines[index++];
            }
        };

        List<String> outputs = new ArrayList<>();
        OutputPrinter outputPrinter = new OutputPrinter() {
            @Override
            public void print(String output) {
                outputs.add(output);
            }
        };

        UserInputHandler handler = new UserInputHandler(provider, outputPrinter, word);
        state.update('t');
        handler.getUserInputLetter(state);
        assertThat(outputs.stream().anyMatch(s -> s.contains(ALREADY_USED_MESSAGE)))
            .isTrue();
    }

    @Test
    void getUserInputLetter_shouldHandleQuit() {
        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_WORD);
        WordRecord word = new WordRecord(TEST_WORD, TEST_DEFINITION);

        InputProvider provider = new InputProvider() {
            @Override
            public String getLine() {
                return QUIT_COMMAND;
            }
        };

        UserInputHandler handler = new UserInputHandler(provider, silentOutput, word);

        GameInterruptedException ex = assertThrows(GameInterruptedException.class,
            () -> handler.getUserInputLetter(state));

        assertThat(ex.getResult()).isEqualTo(QUIT_MESSAGE);
    }

    @Test
    void getUserInputLetter_shouldShowDefinitionOnHelpAndThenReturnLetter() {
        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_WORD);
        WordRecord word = new WordRecord(TEST_WORD, TEST_DEFINITION);

        String[] inputs = {HELP_COMMAND, "a"};
        InputProvider provider = new InputProvider() {
            private int index = 0;

            @Override
            public String getLine() {
                return inputs[index++];
            }
        };

        List<String> outputs = new ArrayList<>();
        OutputPrinter outputPrinter = new OutputPrinter() {
            @Override
            public void print(String output) {
                outputs.add(output);
            }
        };

        UserInputHandler handler = new UserInputHandler(provider, outputPrinter, word);

        char result = handler.getUserInputLetter(state);

        assertThat(result).isEqualTo('a');
        assertThat(outputs.stream().anyMatch(s -> s.contains(TEST_DEFINITION))).isTrue();
    }

    @Test
    void getUserInputLetter_shouldRejectInvalidInputAndAskAgain() {
        GameState state = new GameState(DEFAULT_MAX_ATTEMPTS, TEST_WORD);
        WordRecord word = new WordRecord(TEST_WORD, TEST_DEFINITION);

        String[] inputs = {"aa", "b"};
        InputProvider provider = new InputProvider() {
            private int index = 0;

            @Override
            public String getLine() {
                return inputs[index++];
            }
        };

        List<String> outputs = new ArrayList<>();
        OutputPrinter outputPrinter = new OutputPrinter() {
            @Override
            public void print(String output) {
                outputs.add(output);
            }
        };

        UserInputHandler handler = new UserInputHandler(provider, outputPrinter, word);

        char result = handler.getUserInputLetter(state);

        assertThat(result).isEqualTo('b');
        assertThat(outputs.stream().anyMatch(s -> s.contains(INVALID_INPUT_MESSAGE))).isTrue();
    }

    @Test
    void argumentsForTestingModeHaveToBeOfEqualLength() {
        // Arrange
        TestEngine engine = new TestEngine(TEST_WORD, "a");
        TestEngine engine2 = new TestEngine(TEST_WORD, "abacaba");
        TestEngine engine3 = new TestEngine(TEST_WORD, "");

        // Act & Assert
        assertThat(engine.play()).isEqualTo(INCORRECT_TESTING_INPUT);
        assertThat(engine2.play()).isEqualTo(INCORRECT_TESTING_INPUT);
        assertThat(engine3.play()).isEqualTo(INCORRECT_TESTING_INPUT);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5, 10})
    void shouldLoseWithAnyMaxAttempts(int maxAttempts) {
        String wrongLetters = WRONG_LETTERS.substring(0, maxAttempts);
        String secretWord = "aaaaaaaaaa".substring(0, maxAttempts);
        TestEngine engine = new TestEngine(secretWord, wrongLetters);

        // Act
        String result = engine.play();

        // Assert
        assertThat(result).endsWith(";NEG");
    }

    @Test
    void askDifficulty_shouldReturnQuitWhenUserEntersQuit() {
        InputProvider provider = new InputProvider() {
            @Override
            public String getLine() {
                return QUIT_COMMAND;
            }
        };

        String result = InputDifficultyHandler.askDifficulty(
            "Choose difficulty:", VALID_DIFFICULTIES,
            provider, silentOutput
        );

        assertThat(result).isEqualTo(QUIT);
    }

    @Test
    void askDifficulty_shouldHandleNullInput() {
        // Arrange
        InputProvider provider = new InputProvider() {
            @Override
            public String getLine() {
                return null;
            }
        };

        // Act & Assert
        GameInterruptedException exception = assertThrows(GameInterruptedException.class, () ->
            InputDifficultyHandler.askDifficulty("Choose:", VALID_DIFFICULTIES,
                provider, silentOutput)
        );
        assertThat(exception.getResult()).isEqualTo("Game cancelled by user.");
    }

    @Test
    void askDifficulty_shouldHandleDifferentCase() {
        // Arrange
        InputProvider provider = new InputProvider() {
            @Override
            public String getLine() {
                return "EaSy";
            }
        };

        // Act
        String result = InputDifficultyHandler.askDifficulty(
            "Choose:", VALID_DIFFICULTIES, provider, silentOutput
        );

        // Assert
        assertThat(result).isEqualTo("easy");
    }

    @Test
    void askDifficulty_shouldReturnRandomValueIfNotInValidOptions() {
        // Arrange
        InputProvider provider = new InputProvider() {
            @Override
            public String getLine() {
                return "invalid";
            }
        };

        Set<String> valid = VALID_DIFFICULTIES;

        // Act
        String result = InputDifficultyHandler.askDifficulty("Choose:", valid, provider, silentOutput);

        // Assert
        assertThat(result).isIn(valid);
    }

    @Test
    void play_shouldReturnPOSIfUserWins() {
        // Arrange
        InputProvider input = new InputProvider() {
            private int idx = 0;
            private final String[] inputs = {"easy", "easy", "t", "e", "s", "t"};

            @Override
            public String getLine() {
                return inputs[idx++];
            }
        };

        List<String> outputs = new ArrayList<>();
        String result = getString(outputs, input);

        // Assert
        assertThat(result).isEqualTo("test;POS");
        assertThat(outputs.stream().anyMatch(s -> s.contains("Congratulations, you won!"))).isTrue();
    }

    private static String getString(List<String> outputs, InputProvider input) {
        OutputPrinter printer = new OutputPrinter() {
            @Override
            public void print(String output) {
                outputs.add(output);
            }
        };

        Dictionary dictionary = new Dictionary() {
            @Override
            public WordRecord getRandomWord(String difficulty) {
                return new WordRecord(TEST_WORD, TEST_DEFINITION);
            }
        };

        InteractiveEngine engine = new InteractiveEngine(dictionary, input, printer);

        // Act
        return engine.play();
    }

    @Test
    void play_shouldReturnNEGIfUserFails() {
        // Arrange
        InputProvider input = new InputProvider() {
            private int idx = 0;
            private final String[] inputs = {"random", "ultra-hard", "x", "y", "z", "q", "w", "e", "r", "t"};

            @Override
            public String getLine() {
                return inputs[idx++];
            }
        };

        List<String> outputs = new ArrayList<>();
        OutputPrinter printer = new OutputPrinter() {
            @Override
            public void print(String output) {
                outputs.add(output);
            }
        };

        Dictionary dictionary = new Dictionary() {
            @Override
            public WordRecord getRandomWord(String difficulty) {
                return new WordRecord(TEST_WORD, TEST_DEFINITION);
            }
        };

        InteractiveEngine engine = new InteractiveEngine(dictionary, input, printer);

        // Act
        String result = engine.play();

        // Assert
        assertThat(result).endsWith(";NEG");
        assertThat(outputs.stream().anyMatch(s -> s.contains("Unfortunately, you lost :("))).isTrue();
    }
}
