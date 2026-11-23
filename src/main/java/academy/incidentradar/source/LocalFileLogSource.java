package academy.incidentradar.source;

import academy.incidentradar.exception.CliValidationException;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Источник логов из локальной файловой системы */
public final class LocalFileLogSource implements LogSource {

    private final Path path;

    public LocalFileLogSource(Path path) {
        if (!Files.exists(path)) {
            throw new CliValidationException("Файл не существует: " + path);
        }
        if (!Files.isRegularFile(path)) {
            throw new CliValidationException("Путь не указывает на обычный файл: " + path);
        }
        String name = path.getFileName().toString();
        if (!name.endsWith(".log") && !name.endsWith(".txt")) {
            throw new CliValidationException("Неподдерживаемое расширение файла: " + name);
        }
        this.path = path;
    }

    @Override
    public String name() {
        return path.getFileName().toString();
    }

    @Override
    public BufferedReader openReader() throws IOException {
        return Files.newBufferedReader(path, StandardCharsets.UTF_8); // открывает поток чтение файла ОС
    }
}
