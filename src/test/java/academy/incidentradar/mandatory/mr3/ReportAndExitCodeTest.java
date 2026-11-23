package academy.incidentradar.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.support.CliRunner;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: отчёты и коды возврата — blackbox-проверки CLI. */
@DisplayName("MR3. Отчёты и коды возврата")
class ReportAndExitCodeTest {

    private static final String SIZES_LOG = "samples/logs/reference-sizes.log";

    @TempDir
    Path directory;

    @Test
    @DisplayName("JSON-отчёт валиден и содержит все обязательные поля")
    void jsonReportIsValidAndComplete() throws IOException {
        var output = directory.resolve("report.json");
        var result = CliRunner.run("--path", SIZES_LOG, "--output-format", "json", "--output-path", output.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        var json = Files.readString(output);
        var report = JsonMapper.builder().build().readTree(json);
        assertThat(report.size()).isEqualTo(5);
        assertThat(report.required("files").size()).isEqualTo(1);
        assertThat(report.at("/files/0").asText()).isEqualTo("reference-sizes.log");
        assertThat(report.required("totalRequestsCount").longValue()).isEqualTo(5);
        assertThat(report.at("/responseSizeInBytes/average").isNumber()).isTrue();
        assertThat(json).contains("300.00");
        assertThat(report.at("/responseSizeInBytes/max").longValue()).isEqualTo(500);
        assertThat(report.at("/responseSizeInBytes/p95").longValue()).isEqualTo(500);
        assertThat(report.required("resources").size()).isEqualTo(1);
        assertThat(report.at("/resources/0/resource").asText()).isEqualTo("/api/v1/cards");
        assertThat(report.at("/resources/0/count").longValue()).isEqualTo(5);
        assertThat(report.required("responseCodes").size()).isEqualTo(1);
        assertThat(report.at("/responseCodes/0/code").intValue()).isEqualTo(200);
        assertThat(report.at("/responseCodes/0/count").longValue()).isEqualTo(5);
    }

    @Test
    @DisplayName("Markdown-отчёт содержит заголовок и таблицы")
    void markdownReportHasHeaderAndTables() throws IOException {
        var output = directory.resolve("report.md");
        var result = CliRunner.run("-p", SIZES_LOG, "-f", "markdown", "-o", output.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(Files.readString(output))
                .startsWith("# Отчёт Incident Radar")
                .contains(
                        "| Файл или URL |",
                        "| reference-sizes.log |",
                        "| Метрика | Значение |",
                        "| Всего запросов | 5 |",
                        "| Средний размер ответа (байт) | 300.00 |",
                        "| Максимальный размер ответа (байт) | 500 |",
                        "| p95 размера ответа (байт) | 500 |",
                        "| Ресурс | Запросов |",
                        "| /api/v1/cards | 5 |",
                        "| HTTP-код | Запросов |",
                        "| 200 | 5 |");
    }

    @Test
    @DisplayName("Существующий файл отчёта не перезаписывается -> ошибка")
    void existingOutputFileIsNotOverwritten() throws IOException {
        var output = Files.writeString(directory.resolve("report.md"), "предыдущий отчёт");
        var result = CliRunner.run("--path", SIZES_LOG, "--output-path", output.toString());

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(result.stderr()).contains("Файл отчёта уже существует");
        assertThat(Files.readString(output)).isEqualTo("предыдущий отчёт");
    }

    @Test
    @DisplayName("Успешный запуск -> exit code 0")
    void successfulRunExitsWithZero() {
        var output = directory.resolve("report.md");
        var result = CliRunner.run("--path", SIZES_LOG, "--output-path", output.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(output).isRegularFile();
    }

    @Test
    @DisplayName("Некорректное использование -> exit code 2, а не 1")
    void misuseExitsWithTwoNotOne() {
        var output = directory.resolve("wrong.md");
        var result = CliRunner.run("--path", SIZES_LOG, "--output-format", "json", "--output-path", output.toString());

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(output).doesNotExist();
    }
}
