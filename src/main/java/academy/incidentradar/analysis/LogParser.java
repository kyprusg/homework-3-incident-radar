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
        var match = LINE.matcher(line);
        if (!match.matches()) {
            return Optional.empty();
        }

        try {
            return Optional.of(new LogRecord(
                    OffsetDateTime.parse(match.group("time"), TIMESTAMP),
                    match.group("method"),
                    match.group("resource"),
                    match.group("protocol"),
                    Integer.parseInt(match.group("status")),
                    Long.parseLong(match.group("bytes")),
                    new LogRecord.Details(
                            match.group("address"),
                            match.group("user"),
                            match.group("referer"),
                            match.group("agent"))));
        } catch (DateTimeParseException | NumberFormatException ignored) {
            return Optional.empty();
        }
    }
}
