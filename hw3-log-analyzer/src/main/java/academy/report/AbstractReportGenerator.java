package academy.report;

import academy.model.PathOrUrl;
import academy.processor.LogStatistics;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractReportGenerator {

    public void generate(LogStatistics stats, List<PathOrUrl> files, Path outputPath) {
        List<String> fileNames = files.stream().map(PathOrUrl::toString).collect(Collectors.toList());

        String content = generateString(stats, fileNames);

        try {
            Files.writeString(outputPath, content);
        } catch (IOException e) {
            throw new RuntimeException("Cannot write report to " + outputPath, e);
        }
    }

    protected abstract String generateString(LogStatistics stats, List<String> files);
}
