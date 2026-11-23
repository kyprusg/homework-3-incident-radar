package academy.incidentradar.report;

import academy.incidentradar.cli.OutputFormat;
import academy.incidentradar.exception.CliValidationException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Форматирует отчёт и сохраняет его в новый файл. */
public final class ReportWriter {

    private ReportWriter() {}

    public static void write(Path path, OutputFormat format, ReportData report) throws IOException {
        String content =
                switch (format) {
                    case JSON -> JsonReportFormatter.format(report);
                    case MARKDOWN -> MarkdownReportFormatter.format(report);
                };

        // CREATE_NEW проверяет существование и создаёт файл одной операцией.
        // Отдельная проверка в CLI даёт раннюю ошибку, если файл уже существует.
        boolean created = false;
        try (var writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            created = true;
            writer.write(content);
        } catch (FileAlreadyExistsException e) {
            throw new CliValidationException("Файл отчёта уже существует: " + path, e);
        } catch (IOException e) {
            if (created) {
                deletePartialReport(path, e);
            }
            throw e;
        }
    }

    private static void deletePartialReport(Path path, IOException writeFailure) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException cleanupFailure) {
            writeFailure.addSuppressed(cleanupFailure);
        }
    }
}
