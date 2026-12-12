package academy.incidentradar.source;

import academy.incidentradar.exception.CliValidationException;
import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/** разрешения пути в список источников логов. */
public final class LogSourceResolver {

    private LogSourceResolver() {}

    // Разрешает путь, glob-маску или URL в список источников логов.
    public static List<LogSource> resolve(@Nullable String pathPattern) {
        if (pathPattern == null || pathPattern.isBlank()) {
            throw new CliValidationException("Параметр --path обязателен и не может быть пустым");
        }

        try {
            return resolvePath(pathPattern);
        } catch (IllegalArgumentException e) {
            throw new CliValidationException("Некорректное значение --path: " + pathPattern, e);
        }
    }

    private static List<LogSource> resolvePath(String pathPattern) {
        // 1. HTTP / HTTPS URL
        if (pathPattern.startsWith("http://") || pathPattern.startsWith("https://")) {
            var uri = URI.create(pathPattern);
            if (uri.getHost() == null) {
                throw new CliValidationException("URL должен содержать имя хоста: " + pathPattern);
            }
            return List.of(new HttpLogSource(uri));
        }

        // 2. Glob-маска
        if (pathPattern.contains("*") || pathPattern.contains("?") || pathPattern.contains("{")) {
            return resolveGlob(pathPattern);
        }

        // 3. Одиночный локальный файл
        return List.of(new LocalFileLogSource(Path.of(pathPattern)));
    }

    // вспомогательный метод для поиска по glob-маске
    private static List<LogSource> resolveGlob(String globPattern) {
        String normalized = globPattern.replace('\\', '/');
        int firstWildcard =     findFirstWildcard(normalized);

        final Path baseDir = findBaseDir(normalized, firstWildcard);

        if (!Files.exists(baseDir)) {
            throw new CliValidationException("Базовая директория для glob-маски не существует: " + baseDir);
        }

        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + normalized);
        List<LogSource> sources = new ArrayList<>();

        try (Stream<Path> stream = Files.walk(baseDir)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.endsWith(".log") || name.endsWith(".txt");
                    })
                    .filter(p -> matcher.matches(p) || matcher.matches(baseDir.relativize(p)))
                    .sorted()
                    .forEach(p ->
                            sources.add(new LocalFileLogSource(p))); // оборачиваем каждый путь в LocalFileLogSource
        } catch (IOException e) {
            throw new CliValidationException("Ошибка обхода файловой системы по маске: " + globPattern, e);
        }

        if (sources.isEmpty()) {
            throw new CliValidationException("По маске не найдено ни одного файла: " + globPattern);
        }
        return sources;
    }

    // поиск стартовой папки
    private static Path findBaseDir(String normalized, int firstWildcard) {
        if (firstWildcard > 0) {
            int lastSlash = normalized.lastIndexOf('/', firstWildcard);
            if (lastSlash == 0) {
                return Path.of("/");
            }
            if (lastSlash != -1) {
                return Path.of(normalized.substring(0, lastSlash));
            }
        }
        return Path.of(".");
    }

    private static int findFirstWildcard(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '*' || c == '?' || c == '{') {
                return i;
            }
        }
        return -1;
    }
}
