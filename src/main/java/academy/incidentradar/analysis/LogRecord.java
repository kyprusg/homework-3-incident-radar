package academy.incidentradar.analysis;

import java.time.OffsetDateTime;

public record LogRecord(
        OffsetDateTime timestamp,
        String method,
        String resource,
        String protocol,
        int status,
        long responseBytes,
        Details details) {

    public record Details(String remoteAddress, String remoteUser, String referer, String userAgent) {}
}
