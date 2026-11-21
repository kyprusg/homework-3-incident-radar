package academy.incidentradar.analysis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

final class StatisticsAccumulator {

    private static final int TOP_LIMIT = 10;
    private static final int AVERAGE_SCALE = 2;
    private static final int ONE_TWENTIETH = 20;
    private static final Comparator<Map.Entry<String, Long>> RESOURCE_ORDER = Map.Entry.<String, Long>comparingByValue(
                    Comparator.reverseOrder())
            .thenComparing(Map.Entry.comparingByKey());

    private final Map<Integer, Long> codes = new HashMap<>();
    private final Map<String, Long> resources = new HashMap<>();
    private final TreeMap<Long, Long> sizeFrequencies = new TreeMap<>();
    private long total;
    private BigDecimal sum = BigDecimal.ZERO;

    // Учитывает один запрос, который уже прошёл парсинг и фильтр по датам.
    void add(LogRecord record) {
        total++;
        codes.merge(record.status(), 1L, Long::sum);
        resources.merge(record.resource(), 1L, Long::sum);
        sizeFrequencies.merge(record.responseBytes(), 1L, Long::sum);
        sum = sum.add(BigDecimal.valueOf(record.responseBytes()));
    }

    // Берёт десять самых частых ресурсов и собирает итог по всем запросам.
    LogStatistics snapshot() {
        var top = resources.entrySet().stream()
                .sorted(RESOURCE_ORDER)
                .limit(TOP_LIMIT)
                .map(entry -> new LogStatistics.ResourceCount(entry.getKey(), entry.getValue()))
                .toList();
        return new LogStatistics(total, codes, top, responseSize());
    }

    // Для пустой выборки возвращает нули. Иначе считает среднее и берёт максимум из TreeMap.
    private LogStatistics.ResponseSize responseSize() {
        if (total == 0) {
            return new LogStatistics.ResponseSize(BigDecimal.ZERO.setScale(AVERAGE_SCALE), 0, 0);
        }

        var average = sum.divide(BigDecimal.valueOf(total), AVERAGE_SCALE, RoundingMode.HALF_UP);
        return new LogStatistics.ResponseSize(average, sizeFrequencies.lastKey(), percentile95());
    }

    // Ищет размер в позиции p95 по накопленной частоте, обходя размеры от меньшего к большему.
    private long percentile95() {
        // ceil(0.95 * total) == total - floor(total / 20)
        long rank = total - total / ONE_TWENTIETH;
        long cumulative = 0;
        for (var entry : sizeFrequencies.entrySet()) {
            cumulative += entry.getValue();
            if (cumulative >= rank) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Частоты размеров не согласуются с числом запросов");
    }
}
