package academy.incidentradar.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.Main;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: валидация аргументов командной строки. */
@DisplayName("MR1. Валидация аргументов CLI")
class CliValidationTest {

    @Test
    @DisplayName("Не передан обязательный --path -> exit code 2")
    void missingPathExitsWithTwo() {
        int exitCode = Main.run("--output-format", "markdown");
        assertThat(exitCode).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"xml", "csv", "txt"})
    @DisplayName("Неподдерживаемый --output-format \"{0}\" -> exit code 2")
    void unsupportedOutputFormatExitsWithTwo(String format) {
        int exitCode = Main.run("--path", "dummy.log", "--output-format", format);
        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("--from больше или равен --to -> exit code 2")
    void fromNotBeforeToExitsWithTwo() {
        int exitCode = Main.run(
                "--path", "dummy.log",
                "--from", "2026-11-11",
                "--to", "2025-11-10");
        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("Несуществующий локальный файл -> exit code 2")
    void missingLocalFileExitsWithTwo() {
        int exitCode = Main.run("--path", "non_existing_file_404.log");
        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("Расширение файла отчёта не соответствует формату -> exit code 2")
    void outputExtensionMismatchExitsWithTwo() {
        int exitCode = Main.run(
                "--path", "dummy.log",
                "--output-format", "json",
                "--output-path", "report.md");
        assertThat(exitCode).isEqualTo(2);
    }
}
