package academy.report;

import academy.model.Format;
import java.util.Map;

public class ReportGeneratorFactory {

    private static final Map<Format, AbstractReportGenerator> GENERATORS = Map.of(
            Format.MARKDOWN, new MarkdownReportGenerator(),
            Format.JSON, new JsonReportGenerator(),
            Format.ADOC, new ADocReportGenerator());

    public static AbstractReportGenerator get(Format format) {
        AbstractReportGenerator generator = GENERATORS.get(format);
        if (generator == null) throw new IllegalArgumentException("Unsupported format: " + format);
        return generator;
    }
}
