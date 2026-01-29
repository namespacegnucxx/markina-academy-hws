package academy;

import academy.model.DateRange;
import academy.model.Format;
import academy.model.PathOrUrl;
import academy.processor.LogProcessor;
import academy.processor.LogStatistics;
import academy.report.AbstractReportGenerator;
import academy.report.ReportGeneratorFactory;
import academy.validation.DateValidator;
import academy.validation.FileValidator;
import academy.validation.FormatValidator;
import academy.validation.PathValidator;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "log-analyzer",
        version = "Log Analyzer 1.0",
        mixinStandardHelpOptions = true,
        description = "Log Analyzer (NGINX)")
public class Application implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    @Option(
            names = {"--path", "-p"},
            required = true,
            description = "Path(s) to NGINX log files",
            paramLabel = "FILE_OR_URL")
    private List<String> path;

    @Option(
            names = {"--format", "-f"},
            required = true,
            description = "Output format: json, markdown, adoc",
            paramLabel = "FORMAT")
    private String oldFormat;

    @Option(
            names = {"--output", "-o"},
            required = true,
            description = "Output file path",
            paramLabel = "OUTPUT_FILE")
    private String output;

    @Option(
            names = {"--from"},
            description = "Start date: ISO8601 (YYYY-MM-DD)",
            paramLabel = "DATE")
    private String fromDate;

    @Option(
            names = {"--to"},
            description = "Finish date: ISO8601 (YYYY-MM-DD)",
            paramLabel = "DATE")
    private String toDate;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        PathValidator pathValidator = new PathValidator();
        FileValidator fileValidator = new FileValidator();
        DateValidator dateValidator = new DateValidator();

        try {
            List<PathOrUrl> paths = pathValidator.validateAndResolve(path);
            DateRange dateRange = dateValidator.validateAndResolve(fromDate, toDate);
            Format format = FormatValidator.getFormat(oldFormat);
            Path outputPath = fileValidator.validateAndResolve(output, format);

            LogProcessor processor = new LogProcessor();
            LogStatistics stats = processor.process(paths, dateRange);

            AbstractReportGenerator writer = ReportGeneratorFactory.get(format);
            writer.generate(stats, paths, outputPath);
        } catch (IllegalArgumentException e) {
            log.error("Invalid input: {}", e.getMessage());
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage(), e);
        } catch (RuntimeException e) {
            log.error("Processing failed", e);
            throw new RuntimeException(e);
        }
    }
}
