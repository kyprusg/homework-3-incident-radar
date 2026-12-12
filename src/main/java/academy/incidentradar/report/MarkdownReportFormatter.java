package academy.incidentradar.report;

final class     MarkdownReportFormatter {

    private MarkdownReportFormatter() {}

    static String format(ReportData report) {
        var text = new StringBuilder("""
            # Отчёт Incident Radar

            ## Источники

            | Файл или URL |
            | --- |
            """);
        for (var file : report.files()) {
            text.append("| ").append(escapeCell(file)).append(" |\n");
        }

        var sizes = report.responseSizeInBytes();
        text.append("""

            ## Общая статистика

            | Метрика | Значение |
            | --- | ---: |
            """);
        row(text, "Всего запросов", report.totalRequestsCount());
        row(text, "Средний размер ответа (байт)", sizes.average().toPlainString());
        row(text, "Максимальный размер ответа (байт)", sizes.max());
        row(text, "p95 размера ответа (байт)", sizes.p95());

        text.append("""

            ## Ресурсы

            | Ресурс | Запросов |
            | --- | ---: |
            """);
        for (var resource : report.resources()) {
            row(text, escapeCell(resource.resource()), resource.count());
        }

        text.append("""

            ## Коды ответа

            | HTTP-код | Запросов |
            | --- | ---: |
            """);
        for (var status : report.responseCodes()) {
            row(text, status.code(), status.count());
        }
        return text.toString();
    }

    private static void row(StringBuilder text, Object label, Object value) {
        text.append("| ").append(label).append(" | ").append(value).append(" |\n");
    }

    // Символы из логов должны отображаться как содержимое ячейки Markdown.
    private static String escapeCell(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("|", "&#124;")
                .replace("\\", "&#92;")
                .replace("`", "&#96;")
                .replace("[", "&#91;")
                .replace("*", "&#42;")
                .replace("_", "&#95;")
                .replace("\r", "&#13;")
                .replace("\n", "&#10;");
    }
}
