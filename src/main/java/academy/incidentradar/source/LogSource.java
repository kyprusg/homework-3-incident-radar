package academy.incidentradar.source;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Потоковый источник логов.
 */
public interface LogSource {

    //Имя или URL источника для отчёта.
    String name();

    //Открывает потоковый читатель для чтения строк без загрузки всего файла в память.
    BufferedReader openReader() throws IOException;
}
