package br.com.easyescala.scheduling.domain.generator;

import br.com.easyescala.scheduling.domain.CoverageRequirement;
import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Fair order to work on a holiday: fewer holidays worked in the year, then who did not work the last one, then name.
 */
public record HolidayQueue(List<HolidayCandidate> order) {

    private static final Comparator<HolidayCandidate> FAIRNESS = Comparator
            .comparingInt(HolidayCandidate::workedInYear)
            .thenComparing(HolidayCandidate::workedLast)
            .thenComparing(HolidayCandidate::name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(HolidayCandidate::employeeId);

    public HolidayQueue {
        order = order.stream().sorted(FAIRNESS).toList();
    }

    /**
     * Fills each shift, in the order of the coverage, with the next people of the queue. Nobody gets two shifts.
     */
    public List<ShiftSuggestion> suggest(DepartmentCoverage coverage) {
        var next = order.iterator();
        return coverage.requirements().stream().filter(requirement -> requirement.holiday() > 0)
                .map(requirement -> suggestion(requirement, next)).toList();
    }

    private static ShiftSuggestion suggestion(CoverageRequirement requirement, Iterator<HolidayCandidate> next) {
        var suggested = Stream.generate(() -> next).limit(requirement.holiday()).takeWhile(Iterator::hasNext)
                .map(Iterator::next).map(HolidayCandidate::employeeId).toList();
        return new ShiftSuggestion(requirement.shiftId(), requirement.holiday(), suggested);
    }

    public record ShiftSuggestion(UUID shiftId, int needed, List<UUID> employeeIds) {
    }
}
