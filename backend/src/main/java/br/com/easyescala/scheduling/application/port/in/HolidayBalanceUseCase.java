package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.holiday.HolidayBalance;
import br.com.easyescala.scheduling.domain.holiday.HolidayOpening;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.UUID;

/**
 * Holiday days off owed to an employee.
 */
public interface HolidayBalanceUseCase {

    EmployeeBalance find(AccessScope scope, UUID employeeId);

    /**
     * Informs what happened before the system, which replaces what was informed earlier. Only for the admin.
     */
    EmployeeBalance setOpening(AccessScope scope, UUID employeeId, NewOpening opening);

    record NewOpening(HolidayOpening opening, String note) {
    }

    /**
     * The note is the one of the opening, if any.
     */
    record EmployeeBalance(HolidayBalance balance, int workedInYear, String note) {
    }
}
