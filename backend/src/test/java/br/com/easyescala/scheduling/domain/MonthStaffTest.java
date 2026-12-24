package br.com.easyescala.scheduling.domain;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.FEBRUARY_2027;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MonthStaffTest {

    @Test
    void shouldIgnoreEmployeesWithoutDaysInTheMonth() {
        var staff = staff(member(ANA, "2027-02-27", "2027-02-28"), member(BRUNO, "2027-01-30", "2027-01-31"));

        assertThat(staff.employeeIds()).containsExactly(ANA);
    }

    @Test
    void shouldFillMissingDaysAndDropDaysOutsideTheDepartment() {
        var staff = staff(member(ANA, "2027-02-27", "2027-02-28"));
        var saved = work(ANA, "2027-02-28", "05:00", "13:00");
        var outside = work(ANA, "2027-02-01", "05:00", "13:00");

        var days = staff.completeMonth(List.of(outside, saved));

        assertThat(days).containsExactly(ScheduleFixtures.off(ANA, "2027-02-27", DayKind.UNSET), saved);
    }

    @Test
    void shouldMarkTwelveByThirtySixOnlyWhileThatPatternIsInForce() {
        var first = ShiftFixtures.dates("2027-02-01", "2027-02-01").getFirst();
        var definition = new PatternDefinition("12x36", true, List.of(PatternPosition.rest()));
        var assignment = new PatternAssignment(UUID.randomUUID(), ANA, SchedulePattern.create(definition), first,
                new Validity(first, first), List.of());
        var staff = new MonthStaff(FEBRUARY_2027, List.of(member(ANA, "2027-02-01", "2027-02-02")),
                Map.of(ANA, List.of(assignment)));

        var window = staff.window();

        assertThat(window.twelveByThirtySixDays().get(ANA)).containsExactly(first);
        assertThat(staff.patternNameOf(staff.members().getFirst())).isEmpty();
    }

    private static MonthStaff staff(StaffMember... members) {
        return new MonthStaff(FEBRUARY_2027, List.of(members), Map.of());
    }

    private static StaffMember member(UUID id, String from, String to) {
        return new StaffMember(id, "Nome", "Frentista", ShiftFixtures.dates(from, to), Map.of());
    }
}
