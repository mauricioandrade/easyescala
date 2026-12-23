package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.Employee;
import br.com.easyescala.workforce.data.EmployeeRepository;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class EmployeeUniqueness {

    private final EmployeeRepository employees;
    private final EmployeeTimelines timelines;

    EmployeeUniqueness(EmployeeRepository employees, EmployeeTimelines timelines) {
        this.employees = employees;
        this.timelines = timelines;
    }

    void ensureCpfFree(AccessScope scope, String cpf, UUID excludedId) {
        var existing = employees.findByCompanyIdAndCpf(scope.requireCompanyId(), cpf)
                .filter(employee -> !employee.getId().equals(excludedId));
        if (existing.isEmpty()) {
            return;
        }
        var timeline = timelines.of(existing.get().getId());
        if (timeline.status() == EmployeeStatus.DISMISSED && timeline.isWritableBy(scope)) {
            throw EmployeeErrors.cpfOfDismissed(existing.get().getId());
        }
        throw EmployeeErrors.cpfTaken();
    }

    void ensureEmailFree(UUID companyId, String email, UUID excludedId) {
        if (email == null) {
            return;
        }
        var others = employees.findByEmail(companyId, email).stream().map(Employee::getId)
                .filter(id -> !Objects.equals(id, excludedId)).toList();
        if (timelines.of(others).values().stream().anyMatch(t -> t.status() != EmployeeStatus.DISMISSED)) {
            throw EmployeeErrors.emailInUse();
        }
    }
}
