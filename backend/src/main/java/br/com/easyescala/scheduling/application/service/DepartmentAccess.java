package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.DepartmentPort;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class DepartmentAccess {

    private final DepartmentPort departments;

    DepartmentAccess(DepartmentPort departments) {
        this.departments = departments;
    }

    UUID requireEstablishment(AccessScope scope, UUID departmentId) {
        if (!scope.canAccessDepartment(departmentId)) {
            throw new NotFoundException();
        }
        return departments.findEstablishmentOf(scope.requireCompanyId(), departmentId)
                .orElseThrow(NotFoundException::new);
    }
}
