package academy.engine;

import academy.game.GameInterruptedException;
import academy.game.GameState;
import academy.dictionary.Dictionary;
import academy.dictionary.DictionaryException;
import academy.ui.InputDifficultyHandler;
import academy.ui.InputProvider;
import academy.ui.OutputPrinter;

import java.util.Map;
import java.util.Set;

public class InteractiveEngine extends Engine {
    private final Dictionary dictionary;

    private static final Map<String, Integer> DIFFICULTY_MAP = Map.of(
        "easy", 8,
        "medium", 7,
        "hard", 6,
        "ultra-hard", 5
    );

    public InteractiveEngine(Dictionary dictionary,
                             InputProvider inputProvider,
                             OutputPrinter outputPrinter) {
        super(inputProvider, outputPrinter);
        this.dictionary = dictionary;
    }

    public InteractiveEngine() {
        this(new Dictionary(), new InputProvider(), new OutputPrinter());
    }

    @Override
    public String play() throws DictionaryException {
        try {
            String dictionaryDifficulty = InputDifficultyHandler.askDifficulty(
                "Choose dictionary difficulty: [easy]/[medium]/[hard] or random",
                Set.of("easy", "medium", "hard"),
                inputProvider,
                outputPrinter
            );
            if (dictionaryDifficulty.equals(QUIT)) return QUIT_MESSAGE;

            String gameDifficulty = InputDifficultyHandler.askDifficulty(
                "Choose your game mode: [easy]/[medium]/[hard]/[ultra-hard] or random",
                Set.of("easy", "medium", "hard", "ultra-hard"),
                inputProvider,
                outputPrinter
            );
            if (gameDifficulty.equals(QUIT)) return QUIT_MESSAGE;

            int maximumTries = DIFFICULTY_MAP.get(gameDifficulty);

            wordRecord = dictionary.getRandomWord(gameDifficulty);
            GameState state = new GameState(maximumTries, wordRecord.word());

            return emulateGame(state);
        } catch (GameInterruptedException e) {
            return e.getResult();
        }
    }

}
