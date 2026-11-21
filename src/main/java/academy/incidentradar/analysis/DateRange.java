package academy.incidentradar.analysis;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** Включительные границы по календарной дате записи. */
public record DateRange(@Nullable LocalDate from, @Nullable LocalDate to) {

    public boolean includes(LocalDate date) {
        return (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }
}
