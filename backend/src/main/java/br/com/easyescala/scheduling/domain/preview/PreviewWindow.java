package br.com.easyescala.scheduling.domain.preview;

import br.com.easyescala.scheduling.domain.ScheduleContext;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

/**
 * The weeks shown before a pattern is assigned, and the dates whose law the rules need for them.
 */
public record PreviewWindow(LocalDate start) {

    private static final int WEEKS = 4;

    public LocalDate end() {
        return start.plusWeeks(WEEKS).minusDays(1);
    }

    public List<LocalDate> dates() {
        return start.datesUntil(end().plusDays(1)).toList();
    }

    public List<YearMonth> months() {
        return Stream.of(YearMonth.from(start), YearMonth.from(end())).distinct().toList();
    }

    public LocalDate rulesFrom() {
        return start.withDayOfMonth(1).minusDays(ScheduleContext.PREVIOUS_DAYS);
    }

    public LocalDate rulesTo() {
        return YearMonth.from(end()).atEndOfMonth();
    }
}
