package br.com.easyescala.identity.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.Role;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ManagerDepartments {

    private final DepartmentDirectory directory;

    ManagerDepartments(DepartmentDirectory directory) {
        this.directory = directory;
    }

    public Set<UUID> requireFor(UUID companyId, Role role, Set<UUID> departmentIds) {
        if (role != Role.MANAGER) {
            return Set.of();
        }
        if (departmentIds.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "manager-without-departments",
                    "Escolha pelo menos um setor para o gestor.");
        }
        var found = directory.listActiveIn(companyId, departmentIds).stream().map(DepartmentView::id)
                .collect(Collectors.toSet());
        if (!found.equals(departmentIds)) {
            throw new NotFoundException();
        }
        return found;
    }
}
