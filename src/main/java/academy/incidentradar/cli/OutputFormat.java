package academy.incidentradar.cli;

import academy.incidentradar.exception.CliValidationException;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

/** Поддерживаемые форматы отчёта. */
public enum OutputFormat {
    MARKDOWN,
    JSON;

    // Парсит формат из строки аргумента CLI.
    public static OutputFormat fromString(@Nullable String rawFormat) {
        if (rawFormat == null) {
            return MARKDOWN;
        }
        String normalized = rawFormat.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "markdown" -> MARKDOWN;
            case "json" -> JSON;
            default -> throw new CliValidationException("Неподдерживаемый формат отчёта: " + rawFormat);
        };
    }

    /** Проверяет, соответствует ли расширение файла выбранному формату. */
    public boolean matchesExtension(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return switch (this) {
            case MARKDOWN -> lower.endsWith(".md") || lower.endsWith(".markdown");
            case JSON -> lower.endsWith(".json");
        };
    }
}
