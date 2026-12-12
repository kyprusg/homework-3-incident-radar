package academy.incidentradar.report;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.json.JsonMapper;

final class JsonReportFormatter {

    //объект который знает как преобразовывать данные в JSON
    private static final ObjectWriter JSON = JsonMapper.builder().build().writerWithDefaultPrettyPrinter();

    private JsonReportFormatter() {}

    static String format(ReportData report) throws JsonProcessingException {
        return JSON.writeValueAsString(report) + "\n";
    }
}
