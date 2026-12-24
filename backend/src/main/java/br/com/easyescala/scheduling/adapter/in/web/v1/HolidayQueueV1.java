package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.HolidayQueueUseCase.Suggestion;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Who should work on a holiday: everyone available, the fairest first, and the suggestion for each shift.
 */
record HolidayQueueV1(LocalDate date, String holidayName, List<ShiftSuggestionV1> byShift,
        List<QueuedEmployeeV1> order) {

    static HolidayQueueV1 from(Suggestion suggestion) {
        var byShift = suggestion.byShift().stream()
                .map(shift -> new ShiftSuggestionV1(shift.shiftId(), shift.needed(), shift.employeeIds())).toList();
        var order = suggestion.order().stream().map(candidate -> new QueuedEmployeeV1(candidate.employeeId(),
                candidate.name(), candidate.workedInYear(), candidate.workedLast())).toList();
        return new HolidayQueueV1(suggestion.date(), suggestion.holidayName(), byShift, order);
    }

    record ShiftSuggestionV1(UUID shiftId, int needed, List<UUID> suggested) {
    }

    record QueuedEmployeeV1(UUID employeeId, String name, int workedInYear, boolean workedLast) {
    }
}
