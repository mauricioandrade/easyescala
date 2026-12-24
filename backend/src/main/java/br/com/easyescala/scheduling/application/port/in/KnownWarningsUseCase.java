package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.KnownWarningRecord;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.StaffMember;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Recurring legal warnings the company accepts for some employees: still shown, but publishing does not ask
 * about them again. A manager only handles those of employees in their departments.
 */
public interface KnownWarningsUseCase {

    /**
     * The active warnings about people of the department, naming only them.
     */
    List<DepartmentWarning> list(AccessScope scope, UUID departmentId);

    KnownWarningRecord create(AccessScope scope, NewKnownWarning request);

    void revoke(AccessScope scope, UUID id);

    record NewKnownWarning(RuleCode code, Set<UUID> employeeIds, String reason) {
    }

    record DepartmentWarning(KnownWarningRecord warning, List<StaffMember> employees) {
    }
}
