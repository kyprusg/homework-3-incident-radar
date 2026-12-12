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

/** Источник логов по протоколам HTTP/HTTPS */
public final class HttpLogSource implements LogSource {

    private static final int HTTP_OK = 200;

    private final URI uri;
    private final HttpClient client;

    public HttpLogSource(URI uri) {
        this.uri = uri;
        this.client = HttpClient.newHttpClient();
    }

    @Override
    public String name() {
        return uri.toString();
    }

    @Override
    public BufferedReader openReader() throws IOException {
        HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();//собирает описание запроса
        try {
            // Отправляем HTTP-запрос и получаем тело ответа как поток байтов,
            // чтобы читать лог постепенно, не загружая его целиком в память.
            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

            if (response.statusCode() != HTTP_OK) {
                throw new CliValidationException(
                        String.format("URL '%s' вернул статус ошибки: %d", uri, response.statusCode()));
            }
            return new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("HTTP запрос прерван: " + uri, e);
        }
    }
}
