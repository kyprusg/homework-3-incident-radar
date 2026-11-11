package academy.incidentradar.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;

import academy.incidentradar.Main;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.source.LogSourceResolver;
import com.sun.net.httpserver.HttpServer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: источники логов. */
@DisplayName("MR1. Источники логов")
class LogSourceTest {

    private static final int HTTP_OK = 200;
    private static final int HTTP_NOT_FOUND = 404;

    private @Nullable HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("Локальный файл читается")
    void readsLocalFile(@TempDir Path tempDir) throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "line1\nline2\nline3\n");

        List<LogSource> sources = LogSourceResolver.resolve(logFile.toString());
        assertThat(sources).hasSize(1);

        try (BufferedReader reader = sources.get(0).openReader()) {
            assertThat(reader.readLine()).isEqualTo("line1");
            assertThat(reader.readLine()).isEqualTo("line2");
            assertThat(reader.readLine()).isEqualTo("line3");
            assertThat(reader.readLine()).isNull();
        }
    }

    @Test
    @DisplayName("Glob-маска: в отчёт попадают все подошедшие файлы")
    void readsAllFilesMatchingGlob(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("1.log"), "log1\n");
        Files.writeString(tempDir.resolve("2.log"), "log2\n");
        Files.writeString(tempDir.resolve("ignore.csv"), "ignore\n");

        String globPattern = tempDir.toString().replace('\\', '/') + "/*.log";
        List<LogSource> sources = LogSourceResolver.resolve(globPattern);

        assertThat(sources).hasSize(2);
    }

    @Test
    @DisplayName("Лог читается по URL")
    void readsRemoteFile() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/access.log", exchange -> {
            byte[] bytes = "remote_line_1\nremote_line_2\n".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(HTTP_OK, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();

        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/access.log";
        List<LogSource> sources = LogSourceResolver.resolve(url);
        assertThat(sources).hasSize(1);

        try (BufferedReader reader = sources.get(0).openReader()) {
            assertThat(reader.readLine()).isEqualTo("remote_line_1");
            assertThat(reader.readLine()).isEqualTo("remote_line_2");
            assertThat(reader.readLine()).isNull();
        }
    }

    @Test
    @DisplayName("URL вернул 404 -> exit code 2")
    void remote404ExitsWithTwo() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/access.log", exchange -> exchange.sendResponseHeaders(HTTP_NOT_FOUND, -1));
        server.start();

        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/access.log";
        int exitCode = Main.run("--path", url);
        assertThat(exitCode).isEqualTo(2);
    }
}
