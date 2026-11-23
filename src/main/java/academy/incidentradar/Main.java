package academy.incidentradar;

import academy.incidentradar.analysis.LogAnalyzer;
import academy.incidentradar.cli.CliValidator;
import academy.incidentradar.cli.OutputFormat;
import academy.incidentradar.exception.CliValidationException;
import academy.incidentradar.report.ReportData;
import academy.incidentradar.report.ReportWriter;
import academy.incidentradar.source.LogSource;
import academy.incidentradar.source.LogSourceResolver;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "incident-radar", mixinStandardHelpOptions = true, description = "CLI-утилита для анализа NGINX-логов.")
/* Точка входа в Incident Radar. */
public final class Main implements Callable<Integer> {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    @Option(
            names = {"--path", "-p"},
            required = true,
            description = "Файл, glob-маска или URL")
    private @Nullable String path;

    @Option(
            names = {"--output-format", "-f"},
            description = "Формат отчёта: json или markdown")
    private @Nullable String outputFormatRaw;

    @Option(
            names = {"--output-path", "-o"},
            description = "Путь к файлу отчёта")
    private @Nullable Path outputPath;

    @Option(
            names = {"--from"},
            description = "Начало периода (включительно)")
    private @Nullable String from;

    @Option(
            names = {"--to"},
            description = "Конец периода (включительно)")
    private @Nullable String to;

    private Main() {}

    // Picocli вызывает этот метод после разбора аргументов. Здесь запускается анализ.
    @Override
    public Integer call() throws Exception {
        OutputFormat format = OutputFormat.fromString(outputFormatRaw);
        var dates = CliValidator.parseDateRange(from, to);
        var reportPath = outputPath;
        CliValidator.validateOutputPath(reportPath, format);

        List<LogSource> sources = LogSourceResolver.resolve(path);

        var statistics = LogAnalyzer.analyze(sources, dates);
        if (reportPath != null) {
            ReportWriter.write(reportPath, format, ReportData.from(sources, statistics));
        }
        LOG.info("Успешно обработано источников: {}, запросов: {}", sources.size(), statistics.totalRequestsCount());
        return 0;
    }

    /** Точка вызова CLI, возвращающая код завершения (для тестов и запуска). */
    public static int run(String... args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        return new CommandLine(new Main())
                .setExecutionExceptionHandler((ex, cmd, parseResult) -> { // перехватывает исключения из call()
                    if (ex instanceof CliValidationException) {
                        LOG.error("Ошибка валидации параметров CLI: {}", ex.getMessage());
                        return 2;
                    }
                    LOG.error("Внутренняя непредвиденная ошибка приложения", ex);
                    return 1;
                })
                .execute(args);
    }

    // Передаёт операционной системе код ошибки при запуске из терминала.
    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
