package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.StaffMember;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RosterPort {

    /**
     * Whether the scope can see the employee.
     */
    boolean isReadable(AccessScope scope, UUID employeeId);

    /**
     * Whether the scope can change the schedule of the employee.
     */
    boolean isWritable(AccessScope scope, UUID employeeId);

    /**
     * Everyone with at least one day in the department in the period, sorted by name.
     */
    List<StaffMember> staffOf(AccessScope scope, UUID departmentId, Period period);

    /**
     * An inclusive date range.
     */
    record Period(LocalDate from, LocalDate to) {
    }
}
