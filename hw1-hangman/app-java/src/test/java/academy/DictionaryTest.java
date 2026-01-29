package academy;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import academy.dictionary.Dictionary;
import academy.dictionary.WordRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class DictionaryTest {

    private Dictionary dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new Dictionary();
    }

    @ParameterizedTest
    @ValueSource(strings = {"easy", "medium", "hard"})
    void dictionary_shouldReturnValidWordRecordWithSpecifiedDifficulty(String difficulty) {
        // Act
        WordRecord wordRecord = dictionary.getRandomWord(difficulty);

        // Assert
        assertAll(
            () -> assertThat(wordRecord).isNotNull(),
            () -> assertThat(wordRecord.word()).isNotBlank(),
            () -> assertThat(wordRecord.definition()).isNotBlank()
        );
    }


    @Test
    void dictionary_shouldReturnDifferentWordsFromAllDifficulties() {
        // Act
        WordRecord easyWord = dictionary.getRandomWord("easy");
        WordRecord mediumWord = dictionary.getRandomWord("medium");
        WordRecord hardWord = dictionary.getRandomWord("hard");

        // Assert
        assertThat(easyWord.word()).isNotEqualTo(mediumWord.word()).isNotEqualTo(hardWord.word());
    }

    @Test
    void dictionary_shouldReturnDifferentWordsOnMultipleCalls() {
        // Act
        WordRecord word1 = dictionary.getRandomWord("easy");
        WordRecord word2 = dictionary.getRandomWord("easy");
        WordRecord word3 = dictionary.getRandomWord("easy");
        WordRecord word4 = dictionary.getRandomWord("easy");

        // Assert
        boolean allSame = word1.word().equals(word2.word()) &&
            word2.word().equals(word3.word()) && word3.word().equals(word4.word());
        assertThat(allSame).isFalse();
    }

    @Test
    void shouldReturnWordFromProvidedList() {
        //Arrange
        Map<String, List<WordRecord>> words = Map.of(
            "easy", List.of(new WordRecord("cat", "animal"), new WordRecord("dog", "animal"))
        );

        Random fixedRandom = new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };

        Dictionary dictionary = new Dictionary(words, fixedRandom);

        //Act
        WordRecord result = dictionary.getRandomWord("easy");

        //Assert
        assertThat(result.word()).isEqualTo("cat");
    }

    @Test
    void dictionary_shouldReturnWordFromCorrectDifficulty() {
        //Arrange
        Map<String, List<WordRecord>> words = Map.of(
            "easy", List.of(new WordRecord("cat", "animal")),
            "hard", List.of(new WordRecord("philosophy", "discipline"))
        );

        Dictionary dictionary = new Dictionary(words, new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        });

        //Act
        WordRecord easy = dictionary.getRandomWord("easy");
        WordRecord hard = dictionary.getRandomWord("hard");

        //Assert
        assertThat(easy.word()).isEqualTo("cat");
        assertThat(hard.word()).isEqualTo("philosophy");
    }

    @Test
    void dictionary_shouldUseRandomToPickDifferentWords() {
        //Arrange
        Map<String, List<WordRecord>> words = Map.of(
            "easy", List.of(new WordRecord("cat", "animal"), new WordRecord("dog", "animal"))
        );

        Random fixedRandom = new Random() {
            private int call = 0;

            @Override
            public int nextInt(int bound) {
                return call++ % bound;
            }
        };

        Dictionary dictionary = new Dictionary(words, fixedRandom);

        //Act
        WordRecord first = dictionary.getRandomWord("easy");
        WordRecord second = dictionary.getRandomWord("easy");

        //Assert
        assertThat(first.word()).isNotEqualTo(second.word());
    }
}
