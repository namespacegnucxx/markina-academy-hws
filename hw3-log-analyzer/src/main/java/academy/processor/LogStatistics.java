package academy.processor;

import academy.model.LogEntry;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LogStatistics {
    private final List<Long> responseSizes = new ArrayList<>();
    private final Map<Integer, Integer> responseCodes = new HashMap<>();
    private final Map<String, Integer> resourceCount = new HashMap<>();
    private final Map<LocalDate, Integer> requestsPerDate = new HashMap<>();
    private final Set<String> uniqueProtocols = new HashSet<>();
    private long totalRequests = 0;
    private double totalResponseSize = 0;
    private double maxResponseSize = 0;

    public void update(LogEntry log) {
        totalRequests++;
        totalResponseSize += log.responseSize();
        maxResponseSize = Math.max(maxResponseSize, log.responseSize());
        responseSizes.add(log.responseSize());
        responseCodes.merge(log.status(), 1, Integer::sum);
        resourceCount.merge(log.resource(), 1, Integer::sum);
        requestsPerDate.merge(log.date(), 1, Integer::sum);
        uniqueProtocols.add(log.protocol());
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public double getMeanResponseSize() {
        if (totalRequests == 0) return 0;
        return getFormattedValue(totalResponseSize / (double) totalRequests);
    }

    public double getMaxResponseSize() {
        return maxResponseSize;
    }

    public double getPercentile(double percentile) {
        if (responseSizes.isEmpty()) return 0;

        List<Long> sorted = new ArrayList<>(responseSizes);
        Collections.sort(sorted);

        double pos = (sorted.size() - 1) * percentile;
        int lowerIndex = (int) Math.floor(pos);
        int upperIndex = (int) Math.ceil(pos);

        if (lowerIndex == upperIndex) {
            return sorted.get(lowerIndex);
        }

        double lowerValue = sorted.get(lowerIndex);
        double upperValue = sorted.get(upperIndex);
        double fraction = pos - lowerIndex;

        return getFormattedValue(lowerValue + fraction * (upperValue - lowerValue));
    }

    public Map<Integer, Integer> getResponseCodes() {
        return Map.copyOf(responseCodes);
    }

    public List<Map.Entry<String, Integer>> getTopResources(int limit) {
        return resourceCount.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .toList();
    }

    public Map<LocalDate, Integer> getRequestsPerDate() {
        return Map.copyOf(requestsPerDate);
    }

    public Set<String> getUniqueProtocols() {
        return Set.copyOf(uniqueProtocols);
    }

    private double getFormattedValue(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
