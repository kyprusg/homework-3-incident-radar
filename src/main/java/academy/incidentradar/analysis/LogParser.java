package academy.incidentradar.analysis;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/** Разбирает строки NGINX combined log. */
public final class LogParser {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern(
                    "dd/MMM/uuuu:HH:mm:ss Z", Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final String QUOTED_CONTENT = "(?:[^\"\\\\]++|\\\\.)*+";
    private static final Pattern LINE = Pattern.compile("(?<address>\\S+) - (?<user>\\S+) \\[(?<time>[^\\]]+)\\] "
            + "\"(?<method>\\S+) (?<resource>\\S+) (?<protocol>HTTP/\\d+(?:\\.\\d+)?)\" "
            + "(?<status>[1-5]\\d{2}) (?<bytes>\\d+) "
            + "\"(?<referer>" + QUOTED_CONTENT + ")\" "
            + "\"(?<agent>" + QUOTED_CONTENT + ")\"");

    private LogParser() {}

    public static Optional<LogRecord> parse(String line) {
        // LINE — шаблон строки NGINX. matcher связывает этот шаблон
        // с конкретной строкой, которую мы сейчас разбираем.
        var match = LINE.matcher(line);

        // matches() проверяет всю строку целиком.
        // Если структура не совпала, возвращаем пустой результат.
        if (!match.matches()) {
            return Optional.empty();
        }

        try {
            // Структура совпала, теперь можно достать поля по именам групп.
            // Optional.of(...) говорит вызывающему коду, что запись разобрана.
            return Optional.of(new LogRecord(
                // Превращаем текст даты в дату и время со смещением из лога.
                OffsetDateTime.parse(match.group("time"), TIMESTAMP),

                // Эти три части запроса регулярное выражение уже разделило.
                match.group("method"),
                match.group("resource"),
                match.group("protocol"),

                // Код ответа и размер нужны как числа для подсчёта статистики.
                Integer.parseInt(match.group("status")),
                Long.parseLong(match.group("bytes")),

                // Собираем остальные поля, которые достали из строки.
                new LogRecord.Details(
                    match.group("address"),
                    match.group("user"),
                    match.group("referer"),
                    match.group("agent"))));
        } catch (DateTimeParseException | NumberFormatException ignored) {
            // Строка может выглядеть правильно, но содержать 30 февраля
            // или число, которое не помещается в long. Считаем её битой.
            return Optional.empty();
        }
    }
}
