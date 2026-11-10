package academy.incidentradar.cli;

import academy.incidentradar.exception.CliValidationException;
import java.util.Locale;

/**
 * Поддерживаемые форматы отчёта.
 */
public enum OutputFormat {
    MARKDOWN("md", "markdown"),
    JSON("json");

    private final String[] extensions;

    OutputFormat(String... extensions) {
        this.extensions = extensions;
    }

    //Парсит формат из строки аргумента CLI.
    public static OutputFormat fromString(String rawFormat) {
        if (rawFormat == null) {
            return MARKDOWN;//по умолчанию
        }
        String normalized = rawFormat.trim().toLowerCase();
        return switch (normalized) {
            case "markdown" -> MARKDOWN;
            case "json" -> JSON;
            default -> throw new CliValidationException("Неподдерживаемый формат отчёта: " + rawFormat);
        };
    }

    //Проверяет, соответствует ли расширение файла выбранному формату.
    public boolean matchesExtension(String fileName) {
        String lower = fileName.toLowerCase();
        for (String ext : extensions) {
            if (lower.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }
}
