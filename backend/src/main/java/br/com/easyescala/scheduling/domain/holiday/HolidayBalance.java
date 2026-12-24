package br.com.easyescala.scheduling.domain.holiday;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Holiday days off owed to an employee: the opening plus worked holidays minus holiday days off. Always derived,
 * never stored. A negative balance means days off taken in advance.
 */
public record HolidayBalance(HolidayOpening opening, List<Entry> entries) {

    public HolidayBalance {
        entries = entries.stream().sorted(Comparator.comparing(Entry::date)).toList();
    }

    public static HolidayBalance calculate(HolidayOpening opening, HolidayRecord record) {
        var entries = record.days().stream().filter(day -> !day.date().isBefore(opening.asOf()))
                .flatMap(day -> entryOf(record, day)).toList();
        return new HolidayBalance(opening, entries);
    }

    public int owedDays() {
        return opening.owedDays() + entries.stream().mapToInt(entry -> entry.type().change).sum();
    }

    public int workedIn(int year) {
        var informed = opening.asOf().getYear() == year ? opening.holidaysWorkedInYear() : 0;
        var counted = entries.stream()
                .filter(entry -> entry.type() == EntryType.HOLIDAY_WORKED && entry.date().getYear() == year).count();
        return informed + Math.toIntExact(counted);
    }

    public boolean hasWorkedOn(LocalDate holiday) {
        return entries.contains(new Entry(holiday, EntryType.HOLIDAY_WORKED));
    }

    /**
     * The balance as it was at the start of the date.
     */
    public HolidayBalance before(LocalDate date) {
        return new HolidayBalance(opening, entries.stream().filter(entry -> entry.date().isBefore(date)).toList());
    }

    private static Stream<Entry> entryOf(HolidayRecord record, DayAssignment day) {
        if (record.isOwed(day)) {
            return Stream.of(new Entry(day.date(), EntryType.HOLIDAY_WORKED));
        }
        return day.kind() == DayKind.HOLIDAY_OFF ? Stream.of(new Entry(day.date(), EntryType.DAY_OFF))
                : Stream.empty();
    }

    public record Entry(LocalDate date, EntryType type) {
    }

    public enum EntryType {
        HOLIDAY_WORKED(1),
        DAY_OFF(-1);

        private final int change;

        EntryType(int change) {
            this.change = change;
        }
    }
}
