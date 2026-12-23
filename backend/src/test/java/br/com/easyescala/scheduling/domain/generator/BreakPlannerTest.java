package br.com.easyescala.scheduling.domain.generator;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.MORNING;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.day;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.SHIFTS;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.shift;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.times;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.DayType;
import br.com.easyescala.scheduling.domain.Shift;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BreakPlannerTest {

    private static final String WEDNESDAY = "2027-02-10";
    private static final Map<UUID, String> NAMES = Map.of(person(0), "Ana", person(1), "bruno", person(2), "Carla",
            person(3), "Davi");

    private final BreakPlanner planner = new BreakPlanner(SHIFTS, NAMES);

    @ParameterizedTest(name = "{0} pessoas: {1} às 8, {2} às 9 e {3} às 10")
    @CsvSource({"1, 1, 0, 0", "3, 1, 1, 1", "4, 2, 1, 1"})
    void shouldSpreadPeopleOverTheSlots(int people, long atEight, long atNine, long atTen) {
        var planned = planner.plan(morningOf(people));

        assertThat(List.of(peopleAt(planned, 8), peopleAt(planned, 9), peopleAt(planned, 10)))
                .containsExactly(atEight, atNine, atTen);
    }

    @Test
    void shouldFollowNamesInOrderIgnoringCase() {
        var planned = planner.plan(morningOf(3).reversed());

        assertThat(planned).extracting(DayAssignment::employeeId).containsExactly(person(0), person(1), person(2));
        assertThat(planned).extracting(day -> day.breakTime().start().getHour()).containsExactly(8, 9, 10);
    }

    @Test
    void shouldKeepAndCountBreaksAlreadyPlaced() {
        var days = morningOf(2);
        var kept = days.getLast().withBreakAt(LocalDateTime.parse("2027-02-10T08:00"));

        var planned = planner.plan(List.of(days.getFirst(), kept));

        assertThat(planned).extracting(day -> day.breakTime().start().getHour()).containsExactly(9, 8);
    }

    @Test
    void shouldPlaceSlotAfterMidnightOnTheNextDay() {
        var night = shift(MORNING, times("22:00", "06:00"), null, "02:00");
        var worked = night.workOn(day(person(0), WEDNESDAY), DayType.WEEKDAY);

        var planned = plannerFor(night).plan(List.of(worked));

        assertThat(planned.getFirst().breakTime().start()).isEqualTo(LocalDateTime.parse("2027-02-11T02:00"));
    }

    @Test
    void shouldIgnoreSlotsOutsideTheSundayTimesAndDaysOff() {
        var early = shift(MORNING, times("05:00", "13:00"), times("09:00", "13:00"), "08:00");
        var sunday = early.workOn(day(person(0), "2027-02-07"), DayType.SUNDAY);
        var rest = DayAssignment.of(day(person(1), "2027-02-07"), DayKind.REST);

        var planned = plannerFor(early).plan(List.of(sunday, rest));

        assertThat(planned).containsExactly(sunday, rest);
    }

    private static BreakPlanner plannerFor(Shift shift) {
        return new BreakPlanner(Map.of(shift.id(), shift), NAMES);
    }

    private static List<DayAssignment> morningOf(int people) {
        return IntStream.range(0, people)
                .mapToObj(index -> SHIFTS.get(MORNING).workOn(day(person(index), WEDNESDAY), DayType.WEEKDAY))
                .toList();
    }

    private static long peopleAt(List<DayAssignment> days, int hour) {
        return days.stream().filter(day -> day.breakTime().start().getHour() == hour).count();
    }

    private static UUID person(int index) {
        return new UUID(0, 100 - index);
    }
}
