package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.AssignmentRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.HolidayBalanceRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.LaborRulesPort;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.holiday.HolidayBalance;
import br.com.easyescala.scheduling.domain.holiday.HolidayOpening;
import br.com.easyescala.scheduling.domain.holiday.HolidayRecord;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class HolidayBalances {

    private final HolidayDaysLoader holidayDays;
    private final HolidayBalanceRepositoryPort repository;
    private final AssignmentRepositoryPort assignments;
    private final LaborRulesPort laborRules;

    HolidayBalances(HolidayDaysLoader holidayDays, HolidayBalanceRepositoryPort repository,
            AssignmentRepositoryPort assignments, LaborRulesPort laborRules) {
        this.holidayDays = holidayDays;
        this.repository = repository;
        this.assignments = assignments;
        this.laborRules = laborRules;
    }

    /**
     * The balance of every employee of the list, from all their current schedules.
     */
    Map<UUID, HolidayBalance> of(UUID companyId, Collection<UUID> employeeIds) {
        var openings = repository.findOpenings(companyId, employeeIds);
        var days = holidayDays.load(companyId, employeeIds).stream()
                .collect(Collectors.groupingBy(DayAssignment::employeeId));
        var patterns = assignments.findByEmployees(companyId, employeeIds).stream()
                .collect(Collectors.groupingBy(PatternAssignment::employeeId));
        return employeeIds.stream().distinct().collect(Collectors.toMap(id -> id, id -> {
            var opening = openings.containsKey(id) ? openings.get(id).opening() : HolidayOpening.NONE;
            return HolidayBalance.calculate(opening,
                    recordOf(days.getOrDefault(id, List.of()), patterns.getOrDefault(id, List.of())));
        }));
    }

    private HolidayRecord recordOf(List<DayAssignment> days, List<PatternAssignment> patterns) {
        var worked = days.stream().filter(DayAssignment::isWork).map(DayAssignment::date).collect(Collectors.toSet());
        return new HolidayRecord(days, worked, compensatedDates(worked, patterns));
    }

    private Set<LocalDate> compensatedDates(Set<LocalDate> worked, List<PatternAssignment> patterns) {
        return worked.stream().filter(date -> patterns.stream().filter(pattern -> pattern.isValidOn(date)).findFirst()
                        .filter(pattern -> pattern.pattern().definition().twelveByThirtySix()).isPresent())
                .filter(date -> laborRules.rulesOn(date).twelveByThirtySixHolidayCompensated())
                .collect(Collectors.toSet());
    }
}
