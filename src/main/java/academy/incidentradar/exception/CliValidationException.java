package academy.incidentradar.exception;

/**
 * Исключение выбрасываемое при некорректных аргументах cli или недоступных источниках.
 * Соответствует exit code 2
 */
public final class CliValidationException extends RuntimeException {
    public CliValidationException(String message) {
        super(message);
    }

    public CliValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
