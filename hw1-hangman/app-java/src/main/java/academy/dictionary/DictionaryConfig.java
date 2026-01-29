package academy.dictionary;

import java.util.List;
import java.util.Map;

public record DictionaryConfig(
    Map<String, List<WordRecord>> wordsByDifficulty
) {
}
