package academy.incidentradar.analysis;

import academy.incidentradar.source.LogSource;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Читает источники и считает статистику по подходящим записям. */
public final class LogAnalyzer {

    private static final Logger LOG = LoggerFactory.getLogger(LogAnalyzer.class);

    private LogAnalyzer() {}

    // Читает локальные и HTTP-источники через общий LogSource и возвращает одну статистику на все источники.
    public static LogStatistics analyze(List<LogSource> sources, DateRange dates) throws IOException {
        var statistics = new StatisticsAccumulator();
        for (LogSource source : sources) {
            try (var reader = source.openReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    var parsed = LogParser.parse(line);
                    if (parsed.isEmpty()) {
                        LOG.warn("skipped malformed log line");
                        continue;
                    }
                    // После проверки Optional запись точно есть. Берём день по смещению из этой записи.
                    var record = parsed.orElseThrow();
                    if (dates.includes(record.timestamp().toLocalDate())) {
                        statistics.add(record);
                    }
                }
            }
        }
        return statistics.snapshot();
    }
}
