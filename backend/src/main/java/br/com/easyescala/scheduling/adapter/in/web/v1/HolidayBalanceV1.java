package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.HolidayBalanceUseCase.EmployeeBalance;
import br.com.easyescala.scheduling.domain.holiday.HolidayBalance.Entry;
import br.com.easyescala.scheduling.domain.holiday.HolidayBalance.EntryType;
import br.com.easyescala.scheduling.domain.holiday.HolidayOpening;
import java.time.LocalDate;
import java.util.List;

/**
 * Holiday days off owed (negative when taken in advance). Without an informed opening, it is null.
 */
record HolidayBalanceV1(int balance, int workedInYear, HolidayOpeningV1 opening, List<BalanceEntryV1> entries) {

    static HolidayBalanceV1 from(EmployeeBalance found) {
        var balance = found.balance();
        return new HolidayBalanceV1(balance.owedDays(), found.workedInYear(),
                opening(balance.opening(), found.note()),
                balance.entries().stream().map(BalanceEntryV1::from).toList());
    }

    private static HolidayOpeningV1 opening(HolidayOpening opening, String note) {
        return opening.equals(HolidayOpening.NONE) ? null
                : new HolidayOpeningV1(opening.asOf(), opening.owedDays(), opening.holidaysWorkedInYear(), note);
    }

    record BalanceEntryV1(LocalDate date, EntryType type) {

        private static BalanceEntryV1 from(Entry entry) {
            return new BalanceEntryV1(entry.date(), entry.type());
        }
    }
}
