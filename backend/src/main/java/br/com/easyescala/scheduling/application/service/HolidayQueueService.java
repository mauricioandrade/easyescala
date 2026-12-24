package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.HolidayQueueUseCase;
import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.out.HolidayPort;
import br.com.easyescala.scheduling.domain.CoverageRequirement;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.generator.HolidayCandidate;
import br.com.easyescala.scheduling.domain.generator.HolidayQueue;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class HolidayQueueService implements HolidayQueueUseCase {

    private final ScheduleOpener opener;
    private final ScheduleViewer viewer;
    private final HolidayPort holidays;

    HolidayQueueService(ScheduleOpener opener, ScheduleViewer viewer, HolidayPort holidays) {
        this.opener = opener;
        this.viewer = viewer;
        this.holidays = holidays;
    }

    @Override
    public Suggestion suggest(AccessScope scope, ScheduleRef ref, LocalDate date) {
        var open = opener.open(scope, ref);
        var month = open.month();
        var view = viewer.view(scope.requireCompanyId(), month, open.schedule());
        if (!view.context().isInMonth(date) || !month.holidayNames().containsKey(date)) {
            throw SchedulingErrors.notAHoliday();
        }
        var available = view.context().monthDays().stream().filter(day -> day.date().equals(date))
                .filter(day -> !day.kind().isAbsence()).map(DayAssignment::employeeId).collect(Collectors.toSet());
        var last = lastHolidayBefore(month.department().establishmentId(), date);
        var queue = new HolidayQueue(month.staff().members().stream()
                .filter(member -> available.contains(member.employeeId())).map(member -> {
                    var balance = view.holidayBalances().get(member.employeeId()).before(date);
                    return new HolidayCandidate(member.employeeId(), member.name(), balance.workedIn(date.getYear()),
                            last.filter(balance::hasWorkedOn).isPresent());
                }).toList());
        return new Suggestion(date, month.holidayNames().get(date), queue.suggest(coverageByShiftCode(view.context())),
                queue.order());
    }

    private Optional<LocalDate> lastHolidayBefore(UUID establishmentId, LocalDate date) {
        return holidays.holidaysBetween(establishmentId, date.minusYears(1), date.minusDays(1)).keySet().stream()
                .max(LocalDate::compareTo);
    }

    private static List<CoverageRequirement> coverageByShiftCode(ScheduleContext context) {
        var setup = context.setup();
        var active = setup.shifts().values().stream().filter(shift -> !shift.isArchived())
                .collect(Collectors.toMap(Shift::id, shift -> shift.definition().code()));
        return setup.coverage().requirements().stream().filter(item -> active.containsKey(item.shiftId()))
                .sorted(Comparator.comparing(item -> active.get(item.shiftId()))).toList();
    }
}
