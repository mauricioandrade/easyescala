package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.shared.tenant.AccessScope;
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
}
