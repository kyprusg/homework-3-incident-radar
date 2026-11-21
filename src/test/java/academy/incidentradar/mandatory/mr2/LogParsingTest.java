package academy.incidentradar.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.analysis.LogParser;
import academy.incidentradar.support.CliRunner;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: разбор строки лога. */
@DisplayName("MR2. Парсер строки лога")
class LogParsingTest {

    private static final String REFERENCE_LINE = "93.180.71.3 - - [17/May/2015:08:05:32 +0000] "
            + "\"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3\"";

    @Test
    @DisplayName("Эталонная строка разбирается на корректные поля")
    void referenceLineIsParsedCorrectly() {
        var record = LogParser.parse(REFERENCE_LINE).orElseThrow();

        assertThat(record.timestamp()).isEqualTo(OffsetDateTime.parse("2015-05-17T08:05:32Z"));
        assertThat(record.status()).isEqualTo(304);
        assertThat(record.responseBytes()).isZero();
        assertThat(record.details().remoteAddress()).isEqualTo("93.180.71.3");
        assertThat(record.details().remoteUser()).isEqualTo("-");
        assertThat(record.details().referer()).isEqualTo("-");
        assertThat(record.details().userAgent()).isEqualTo("Debian APT-HTTP/1.3");
    }

    @Test
    @DisplayName("Метод, ресурс и протокол разбираются в три отдельных поля")
    void requestIsSplitIntoThreeFields() {
        var record = LogParser.parse(REFERENCE_LINE).orElseThrow();

        assertThat(record.method()).isEqualTo("GET");
        assertThat(record.resource()).isEqualTo("/downloads/product_1");
        assertThat(record.protocol()).isEqualTo("HTTP/1.1");
    }

    @Test
    @DisplayName("Битая строка пропускается с warning'ом, программа не падает")
    void malformedLineIsSkippedWithWarning() {
        // Проверяем весь путь через CLI, включая предупреждения в stderr.
        var result = CliRunner.run("--path", "samples/logs/malformed.log");

        assertThat(result.exitCode()).isZero();
        assertThat(result.stderr().lines().filter(line -> line.contains("WARN: skipped malformed log line")))
                .hasSize(6);
        assertThat(result.stderr()).contains("запросов: 7");
    }
}
