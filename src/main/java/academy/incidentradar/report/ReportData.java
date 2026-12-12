package academy.incidentradar.report;

import academy.incidentradar.analysis.LogStatistics;
import academy.incidentradar.analysis.LogStatistics.ResourceCount;
import academy.incidentradar.analysis.LogStatistics.ResponseSize;
import academy.incidentradar.source.LogSource;
import java.util.List;
import java.util.Map;

/** Данные, общие для отчётов всех форматов. */
public record ReportData(
        List<String> files,
        long totalRequestsCount,
        ResponseSize responseSizeInBytes,
        List<ResourceCount> resources,
        List<ResponseCode> responseCodes) {

    public ReportData {
        files = List.copyOf(files);
        resources = List.copyOf(resources);
        responseCodes = List.copyOf(responseCodes);
    }

    /** Преобразует источники и результат анализа в данные отчёта. */
    public static ReportData from(List<LogSource> sources, LogStatistics statistics) {
        var files = sources.stream().map(LogSource::name).toList();
        var codes = statistics.responseCodes().entrySet().stream()//получает пары из карты статусов(200->2,404->1)
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new ResponseCode(entry.getKey(), entry.getValue()))
                .toList();
        return new ReportData(
                files,
                statistics.totalRequestsCount(),
                statistics.responseSizeInBytes(),
                statistics.resources(),
                codes);
    }

    public record ResponseCode(int code, long count) {}
}
