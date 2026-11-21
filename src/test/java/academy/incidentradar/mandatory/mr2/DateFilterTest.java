package academy.incidentradar.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.Main;
import academy.incidentradar.analysis.LogAnalyzer;
import academy.incidentradar.analysis.LogStatistics;
import academy.incidentradar.cli.CliValidator;
import academy.incidentradar.source.LocalFileLogSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: фильтрация по датам. */
@DisplayName("MR2. Фильтр по датам")
class DateFilterTest {

    @TempDir
    Path directory;

    private Path log;

    // У каждого теста свой файл. Две строки стоят ровно на календарных границах.
    @BeforeEach
    void createLog() throws IOException {
        log = Files.writeString(directory.resolve("dates.log"), """
                127.0.0.1 - - [01/Mar/2025:12:00:00 +0000] "GET /first HTTP/1.1" 200 1 "-" "-"
                127.0.0.1 - - [02/Mar/2025:00:00:00 +0300] "GET /second HTTP/1.1" 200 2 "-" "-"
                127.0.0.1 - - [03/Mar/2025:23:59:59 -0300] "GET /third HTTP/1.1" 200 3 "-" "-"
                127.0.0.1 - - [04/Mar/2025:12:00:00 +0000] "GET /fourth HTTP/1.1" 200 4 "-" "-"
                """);
    }

    @Test
    @DisplayName("Без --from и --to обрабатываются все записи")
    void noFilterKeepsEverything() throws IOException {
        assertThat(resources(null, null)).containsExactlyInAnyOrder("/first", "/second", "/third", "/fourth");
    }

    @Test
    @DisplayName("Только --from: открытая правая граница")
    void onlyFromIsOpenEnded() throws IOException {
        assertThat(resources("2025-03-02", null)).containsExactlyInAnyOrder("/second", "/third", "/fourth");
    }

    @Test
    @DisplayName("Только --to: открытая левая граница")
    void onlyToIsOpenEnded() throws IOException {
        assertThat(resources(null, "2025-03-03")).containsExactlyInAnyOrder("/first", "/second", "/third");
    }

    @Test
    @DisplayName("Обе границы: период включительно")
    void bothBoundsAreInclusive() throws IOException {
        assertThat(resources("2025-03-02", "2025-03-03")).containsExactlyInAnyOrder("/second", "/third");
    }

    @Test
    void rejectsInvalidDateWithOnlyOneBound() {
        assertThat(Main.run("--path", log.toString(), "--from", "2025-02-30")).isEqualTo(2);
        assertThat(Main.run("--path", log.toString(), "--to", "wrong")).isEqualTo(2);
    }

    // Возвращает имена ресурсов, чтобы тест проверял, какие именно записи прошли фильтр.
    private List<String> resources(@Nullable String from, @Nullable String to) throws IOException {
        var statistics =
                LogAnalyzer.analyze(List.of(new LocalFileLogSource(log)), CliValidator.parseDateRange(from, to));
        return statistics.resources().stream()
                .map(LogStatistics.ResourceCount::resource)
                .toList();
    }
}
