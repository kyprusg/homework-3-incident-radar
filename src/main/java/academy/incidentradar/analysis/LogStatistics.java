package academy.incidentradar.analysis;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Результат анализа, который можно передать слою отчётов. */
public record LogStatistics(
        long totalRequestsCount,
        Map<Integer, Long> responseCodes,
        List<ResourceCount> resources,
        ResponseSize responseSizeInBytes) {

    public LogStatistics {
        responseCodes = Map.copyOf(responseCodes);
        resources = List.copyOf(resources);
    }

    public record ResourceCount(String resource, long count) {}

    public record ResponseSize(BigDecimal average, long max, long p95) {}
}
