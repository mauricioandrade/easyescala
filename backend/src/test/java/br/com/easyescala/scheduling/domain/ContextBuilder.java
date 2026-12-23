package br.com.easyescala.scheduling.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ContextBuilder {

    private final List<DayAssignment> days;
    private final Map<UUID, Set<LocalDate>> allowed = new HashMap<>();
    private final Set<UUID> twelveByThirtySix = new HashSet<>();
    private final Map<DayRef, DayKind> priorKinds = new HashMap<>();
    private final List<KnownWarning> known = new ArrayList<>();
    private final Set<LocalDate> holidays = new HashSet<>();
    private YearMonth month = ScheduleFixtures.FEBRUARY_2027;
    private List<CoverageRequirement> coverage = List.of();
    private ScheduleSettings settings = ScheduleSettings.DEFAULT;

    private ContextBuilder(List<DayAssignment> days) {
        this.days = List.copyOf(days);
    }

    public static ContextBuilder of(DayAssignment... days) {
        return new ContextBuilder(List.of(days));
    }

    public static ContextBuilder of(List<DayAssignment> days) {
        return new ContextBuilder(days);
    }

    public ContextBuilder month(String value) {
        month = YearMonth.parse(value);
        return this;
    }

    public ContextBuilder weekStart(DayOfWeek value) {
        settings = new ScheduleSettings(value, false, 1);
        return this;
    }

    public ContextBuilder allowedOnly(UUID employeeId, Set<LocalDate> dates) {
        allowed.put(employeeId, Set.copyOf(dates));
        return this;
    }

    public ContextBuilder prior(DayRef day, DayKind kind) {
        priorKinds.put(day, kind);
        return this;
    }

    public ContextBuilder known(KnownWarning warning) {
        known.add(warning);
        return this;
    }

    public ContextBuilder holiday(String date) {
        holidays.add(LocalDate.parse(date));
        return this;
    }

    public ContextBuilder twelveByThirtySix(UUID employeeId) {
        twelveByThirtySix.add(employeeId);
        return this;
    }

    public ContextBuilder commerce() {
        settings = new ScheduleSettings(DayOfWeek.MONDAY, true, 1);
        return this;
    }

    public ContextBuilder coverage(CoverageRequirement... requirements) {
        coverage = List.of(requirements);
        return this;
    }

    public ScheduleContext build() {
        var dates = month.atDay(1).minusDays(ScheduleContext.PREVIOUS_DAYS)
                .datesUntil(month.atEndOfMonth().plusDays(1));
        var calendar = new LegalCalendar(holidays, dates.collect(Collectors.toMap(date -> date, ScheduleFixtures::lawOn)));
        days.forEach(day -> allowed.computeIfAbsent(day.employeeId(), id -> allMonthDays()));
        var cycle = twelveByThirtySix.stream().collect(Collectors.toMap(id -> id, id -> allMonthDays()));
        var setup = new ScheduleSetup(settings, Map.of(), new DepartmentCoverage(UUID.randomUUID(), coverage));
        return new ScheduleContext(month, days, new StaffWindow(allowed, cycle), calendar, setup, known,
                priorKinds);
    }

    private Set<LocalDate> allMonthDays() {
        return month.atDay(1).datesUntil(month.atEndOfMonth().plusDays(1)).collect(Collectors.toSet());
    }
}
