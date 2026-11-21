package academy.incidentradar.cli;

import academy.incidentradar.analysis.DateRange;
import academy.incidentradar.exception.CliValidationException;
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

    // Проверяет соответствие расширения выходного файла формату отчёта
    public static void validateOutputExtension(@Nullable Path outputPath, OutputFormat format) {
        if (outputPath == null) {
            return;
        }
        String fileName = outputPath.getFileName().toString();
        if (!format.matchesExtension(fileName)) {
            throw new CliValidationException(
                    String.format("Расширение файла '%s' не соответствует формату %s", fileName, format));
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
