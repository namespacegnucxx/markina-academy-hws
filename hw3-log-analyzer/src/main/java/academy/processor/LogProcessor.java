package academy.processor;

import academy.model.DateRange;
import academy.model.FilePath;
import academy.model.LogEntry;
import academy.model.PathOrUrl;
import academy.model.UrlPath;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.file.Files;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogProcessor {

    private static final Logger log = LoggerFactory.getLogger(LogProcessor.class);

    private final LogParser parser = new LogParser();

    public LogStatistics process(List<PathOrUrl> paths, DateRange range) {
        LogStatistics stats = new LogStatistics();
        for (PathOrUrl pathOrUrl : paths) {
            processSingleFile(pathOrUrl, range, stats);
        }

        return stats;
    }

    private void processSingleFile(PathOrUrl pathOrUrl, DateRange range, LogStatistics stats) {
        BufferedReader reader;

        try {
            if (pathOrUrl instanceof UrlPath url) {
                reader = new BufferedReader(
                        new InputStreamReader(URI.create(url.toString()).toURL().openStream()));
            } else if (pathOrUrl instanceof FilePath file) {
                reader = Files.newBufferedReader(file.getPath());
            } else {
                throw new IllegalStateException("Unknown PathOrUrl type");
            }

            try (reader) {
                String line;
                while ((line = reader.readLine()) != null) {
                    LogEntry entry = parser.parse(line);
                    if (entry == null) {
                        log.warn("Skipped malformed log line");
                        continue;
                    }

                    if (entry.date() == null || !range.contains(entry.date())) continue;

                    stats.update(entry);
                }
            }

        } catch (IOException e) {
            log.error("Cannot read file");
            throw new RuntimeException("Cannot read: " + pathOrUrl, e);
        }
    }
}
