package academy.incidentradar.cli;

import academy.incidentradar.analysis.DateRange;
import academy.incidentradar.exception.CliValidationException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.jspecify.annotations.Nullable;

/** Валидатор параметров командной строки. */
public final class CliValidator {

    private CliValidator() {}

    // Разбирает каждую переданную дату. Если есть обе, проверяет, что from строго раньше to.
    public static DateRange parseDateRange(@Nullable String fromStr, @Nullable String toStr) {
        var from = fromStr == null ? null : parseDate(fromStr, "--from");
        var to = toStr == null ? null : parseDate(toStr, "--to");
        if (from != null && to != null && !from.isBefore(to)) {
            throw new CliValidationException(
                    String.format("Дата --from (%s) должна быть строго меньше даты --to (%s)", fromStr, toStr));
        }
        return new DateRange(from, to);
    }

    /** Проверяет расширение, наличие родительского каталога и отсутствие выходного файла. */
    public static void validateOutputPath(@Nullable Path outputPath, OutputFormat format) {
        if (outputPath == null) {
            return;
        }
        var fileName = outputPath.getFileName();
        if (fileName == null || !format.matchesExtension(fileName.toString())) {
            throw new CliValidationException(
                    String.format("Расширение файла '%s' не соответствует формату %s", outputPath, format));
        }
        if (Files.exists(outputPath, LinkOption.NOFOLLOW_LINKS)) {
            throw new CliValidationException("Файл отчёта уже существует: " + outputPath);
        }
        var parent = outputPath.getParent();
        if (parent != null && (Files.notExists(parent) || Files.isRegularFile(parent))) {
            throw new CliValidationException("Нет каталога для файла отчёта: " + parent);
        }
    }

    // Превращает ошибку разбора даты в ошибку аргумента с именем нужного флага.
    private static LocalDate parseDate(String raw, String paramName) {
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new CliValidationException(
                    String.format(
                            "Параметр %s содержит некорректную дату: '%s' (ожидается ISO формат YYYY-MM-DD)",
                            paramName, raw),
                    e);
        }
    }
}
