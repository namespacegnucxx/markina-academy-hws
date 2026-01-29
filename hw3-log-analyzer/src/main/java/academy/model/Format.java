package academy.model;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum Format {
    JSON(".json", "json"),
    MARKDOWN(".md", "markdown"),
    ADOC(".adoc", "adoc");

    private static final Map<String, Format> NAME_MAP =
            Stream.of(values()).collect(Collectors.toUnmodifiableMap(Format::getName, format -> format));
    private final String extension;
    private final String name;

    Format(String extension, String name) {
        this.extension = extension;
        this.name = name;
    }

    public static Format fromName(String name) {
        Format format = NAME_MAP.get(name.toLowerCase());
        if (format == null) {
            throw new IllegalArgumentException("Unknown format: " + name + ". Available formats: " + NAME_MAP.keySet());
        }
        return format;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return extension;
    }
}
