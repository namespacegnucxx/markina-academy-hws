package academy.dictionary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.*;

public class Dictionary {
    private final Random random;
    private final Map<String, List<WordRecord>> wordsByDifficulty;

    public Dictionary(Map<String, List<WordRecord>> wordsByDifficulty, Random random) {
        this.wordsByDifficulty = Collections.unmodifiableMap(wordsByDifficulty);
        this.random = random;
    }

    public Dictionary() {
        this(loadDictionaryFromYaml(), new Random());
    }

    private static Map<String, List<WordRecord>> loadDictionaryFromYaml() {
        try (InputStream dictionaryStream = Dictionary.class.getClassLoader()
            .getResourceAsStream("dictionary.yaml")) {

            if (dictionaryStream == null) {
                throw new DictionaryException("Dictionary file not found in resources");
            }

            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            DictionaryConfig config = mapper.readValue(dictionaryStream, DictionaryConfig.class);
            return config.wordsByDifficulty();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load dictionary", e);
        }
    }

    public WordRecord getRandomWord(String difficulty) {
        List<WordRecord> words = getWordsForDifficulty(difficulty);
        if (words == null || words.isEmpty()) {
            throw new DictionaryException("No words found for difficulty: " + difficulty);
        }
        return words.get(random.nextInt(words.size()));
    }

    private List<WordRecord> getWordsForDifficulty(String difficulty) {
        return wordsByDifficulty.get(difficulty);
    }
}
