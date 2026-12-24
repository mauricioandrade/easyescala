package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.generator.HolidayCandidate;
import br.com.easyescala.scheduling.domain.generator.HolidayQueue.ShiftSuggestion;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.LocalDate;
import java.util.List;

/**
 * Suggests who works on a holiday. Applying the suggestion is an ordinary edition of the days.
 */
public interface HolidayQueueUseCase {

    Suggestion suggest(AccessScope scope, ScheduleRef schedule, LocalDate date);

    record Suggestion(LocalDate date, String holidayName, List<ShiftSuggestion> byShift,
            List<HolidayCandidate> order) {
    }
}
