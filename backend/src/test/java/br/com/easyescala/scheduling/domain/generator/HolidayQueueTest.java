package br.com.easyescala.scheduling.domain.generator;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.CARLA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.MORNING;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.AFTERNOON;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.CoverageRequirement;
import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import br.com.easyescala.scheduling.domain.generator.HolidayQueue.ShiftSuggestion;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class HolidayQueueTest {

    @Test
    void shouldPutWhoWorkedFewerHolidaysFirst() {
        var queue = new HolidayQueue(List.of(new HolidayCandidate(BRUNO, "Bruno", 3, false),
                new HolidayCandidate(ANA, "Ana", 1, true)));

        assertThat(queue.order()).extracting(HolidayCandidate::name).containsExactly("Ana", "Bruno");
    }

    @Test
    void shouldBreakTiesByLastHolidayAndThenName() {
        var queue = new HolidayQueue(List.of(new HolidayCandidate(ANA, "Ana", 1, true),
                new HolidayCandidate(CARLA, "Carla", 1, false), new HolidayCandidate(BRUNO, "bruno", 1, false)));

        assertThat(queue.order()).extracting(HolidayCandidate::name).containsExactly("bruno", "Carla", "Ana");
    }

    @Test
    void shouldSuggestPeopleForEachShiftWithoutRepeating() {
        var queue = new HolidayQueue(List.of(new HolidayCandidate(ANA, "Ana", 0, false),
                new HolidayCandidate(BRUNO, "Bruno", 1, false), new HolidayCandidate(CARLA, "Carla", 2, false)));
        var coverage = new DepartmentCoverage(UUID.randomUUID(), List.of(holidayNeeds(MORNING, 2),
                holidayNeeds(AFTERNOON, 2)));

        var suggestions = queue.suggest(coverage);

        assertThat(suggestions).containsExactly(new ShiftSuggestion(MORNING, 2, List.of(ANA, BRUNO)),
                new ShiftSuggestion(AFTERNOON, 2, List.of(CARLA)));
    }

    @Test
    void shouldSkipShiftsThatNeedNobodyOnHolidays() {
        var coverage = new DepartmentCoverage(UUID.randomUUID(), List.of(holidayNeeds(MORNING, 0)));

        assertThat(new HolidayQueue(List.of()).suggest(coverage)).isEmpty();
    }

    private static CoverageRequirement holidayNeeds(UUID shiftId, int people) {
        return new CoverageRequirement(shiftId, 0, 0, 0, people);
    }
}
