package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.data.Department;
import java.util.UUID;

record DepartmentV1(UUID id, String name, UUID establishmentId, boolean archived) {

    static DepartmentV1 from(Department department) {
        return new DepartmentV1(department.getId(), department.getName(), department.getEstablishmentId(),
                department.isArchived());
    }
}
