package academy.incidentradar.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.analysis.DateRange;
import academy.incidentradar.analysis.LogAnalyzer;
import academy.incidentradar.analysis.LogStatistics;
import academy.incidentradar.source.LocalFileLogSource;
import academy.incidentradar.source.LogSource;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: подсчёт статистики. */
@DisplayName("MR2. Статистика")
class StatisticsTest {

    @TempDir
    Path directory;

    @Test
    @DisplayName("Распределение кодов: 200,200,404,500,500,500 -> 200:2, 404:1, 500:3")
    void responseCodesAreCounted() throws IOException {
        var statistics = analyze(Path.of("samples/logs/reference-codes.log"));

        assertThat(statistics.totalRequestsCount()).isEqualTo(6);
        assertThat(statistics.responseCodes()).isEqualTo(Map.of(200, 2L, 404, 1L, 500, 3L));
    }

    @Test
    @DisplayName("Top-10 ресурсов отсортирован по убыванию количества")
    void topResourcesAreSortedDescending() throws IOException {
        var statistics =
                analyze(Path.of("samples/logs/access-2025-03-01.log"), Path.of("samples/logs/access-2025-03-02.log"));

        assertThat(statistics.resources())
                .containsExactly(
                        new LogStatistics.ResourceCount("/api/v1/accounts", 581),
                        new LogStatistics.ResourceCount("/api/v1/cards", 489),
                        new LogStatistics.ResourceCount("/api/v1/payments", 405),
                        new LogStatistics.ResourceCount("/api/v1/transfers", 341),
                        new LogStatistics.ResourceCount("/downloads/product_1", 223),
                        new LogStatistics.ResourceCount("/downloads/product_2", 187),
                        new LogStatistics.ResourceCount("/api/v1/statements", 153),
                        new LogStatistics.ResourceCount("/health", 149),
                        new LogStatistics.ResourceCount("/api/v1/limits", 102),
                        new LogStatistics.ResourceCount("/static/app.js", 98));
    }

    @Test
    @DisplayName("Размеры 100..500: average 300, max 500, p95 500")
    void responseSizeStatistics() throws IOException {
        var sizes = analyze(Path.of("samples/logs/reference-sizes.log")).responseSizeInBytes();

        assertThat(sizes.average().toPlainString()).isEqualTo("300.00");
        assertThat(sizes.max()).isEqualTo(500);
        assertThat(sizes.p95()).isEqualTo(500);
    }

    @Test
    @DisplayName("Дробные значения округляются до 2 знаков после запятой")
    void fractionalValuesAreRoundedToTwoDecimals() throws IOException {
        var sizes = analyze(writeLog(line(100) + line(100) + line(102))).responseSizeInBytes();

        assertThat(sizes.average().toPlainString()).isEqualTo("100.67");
    }

    @Test
    @DisplayName("Выбранный метод расчёта p95 зафиксирован и воспроизводим")
    void p95MethodIsDocumentedAndStable() throws IOException {
        // Nearest rank: ceil(0.95 * 20) = 19. В отсортированном ряду 19-й размер равен 10.
        var sizes = analyze(writeLog(line(1000) + line(10).repeat(19))).responseSizeInBytes();

        assertThat(sizes.p95()).isEqualTo(10);
        assertThat(sizes.max()).isEqualTo(1000);
    }

    @Test
    void emptyLogProducesZeroStatistics() throws IOException {
        var statistics = analyze(writeLog(""));

        assertThat(statistics.totalRequestsCount()).isZero();
        assertThat(statistics.responseCodes()).isEmpty();
        assertThat(statistics.resources()).isEmpty();
        assertThat(statistics.responseSizeInBytes())
                .isEqualTo(new LogStatistics.ResponseSize(new BigDecimal("0.00"), 0, 0));
    }

    private Path writeLog(String content) throws IOException {
        return Files.writeString(directory.resolve("sizes.log"), content);
    }

    // Создаёт строку лога с заданным размером ответа. Остальные поля одинаковы.
    private static String line(int bytes) {
        return "127.0.0.1 - - [01/Mar/2025:12:00:00 +0000] \"GET / HTTP/1.1\" 200 %d \"-\" \"-\"\n".formatted(bytes);
    }

    // Запускает анализ одного или нескольких файлов без ограничения по датам.
    private static LogStatistics analyze(Path... paths) throws IOException {
        var sources =
                Arrays.stream(paths).<LogSource>map(LocalFileLogSource::new).toList();
        return LogAnalyzer.analyze(sources, new DateRange(null, null));
    }
}
