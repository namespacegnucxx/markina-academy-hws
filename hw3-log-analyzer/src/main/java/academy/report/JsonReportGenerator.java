package academy.report;

import academy.processor.LogStatistics;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JsonReportGenerator extends AbstractReportGenerator {

    private static final double PERCENTILE_95 = 0.95;
    private final ObjectMapper objectMapper;

    public JsonReportGenerator() {
        objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    protected String generateString(LogStatistics statistics, List<String> files) {
        Report report = new Report(
                files,
                statistics.getTotalRequests(),
                new ResponseSize(
                        statistics.getMeanResponseSize(),
                        statistics.getMaxResponseSize(),
                        statistics.getPercentile(PERCENTILE_95)),
                statistics.getTopResources(Integer.MAX_VALUE).stream()
                        .map(item -> new Resource(item.getKey(), item.getValue()))
                        .toList(),
                statistics.getResponseCodes().entrySet().stream()
                        .map(item -> new ResponseCode(item.getKey(), item.getValue()))
                        .toList(),
                statistics.getRequestsPerDate().entrySet().stream()
                        .map(item -> new RequestPerDate(
                                item.getKey().toString(),
                                item.getKey().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                                item.getValue(),
                                statistics.getTotalRequests() == 0
                                        ? 0
                                        : Math.round(100.0 * item.getValue() / statistics.getTotalRequests() * 100.0)
                                                / 100.0))
                        .toList(),
                new ArrayList<>(statistics.getUniqueProtocols()));

        try {
            return objectMapper.writeValueAsString(report);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException("Cannot serialize report to JSON", ex);
        }
    }

    private record Report(
            List<String> files,
            long totalRequestsCount,
            ResponseSize responseSizeInBytes,
            List<Resource> resources,
            List<ResponseCode> responseCodes,
            List<RequestPerDate> requestsPerDate,
            List<String> uniqueProtocols) {}

    private record ResponseSize(double average, double max, double p95) {}

    private record Resource(String resource, long totalRequestsCount) {}

    private record ResponseCode(int code, long totalResponsesCount) {}

    private record RequestPerDate(
            String date, String weekday, long totalRequestsCount, double totalRequestsPercentage) {}
}
