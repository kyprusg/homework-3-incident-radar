package academy.incidentradar.source;

import academy.incidentradar.exception.CliValidationException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Источник логов по протоколам HTTP/HTTPS */
public final class HttpLogSource implements LogSource {

    private static final int HTTP_OK = 200;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);

    private final URI uri;
    private final HttpClient client;

    public HttpLogSource(URI uri) {
        this.uri = uri;
        this.client = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .build();
    }

    @Override
    public String name() {
        return uri.toString();
    }

    @Override
    public BufferedReader openReader() throws IOException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(uri)
            .timeout(REQUEST_TIMEOUT)
            .GET()
            .build();
        try {
            HttpResponse<InputStream> response =
                client.send(request, HttpResponse.BodyHandlers.ofInputStream());
            InputStream body = response.body();

            if (response.statusCode() != HTTP_OK) {
                var error = new CliValidationException(
                        String.format("URL '%s' вернул статус ошибки: %d", uri, response.statusCode()));
                try{
                    body.close();
                }catch (IOException closeError) {
                    error.addSuppressed(closeError);
                }
                throw error;

            }
            return new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("HTTP запрос прерван: " + uri, e);
        }
    }
}
