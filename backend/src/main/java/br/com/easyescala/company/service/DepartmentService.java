package br.com.easyescala.company.service;

import br.com.easyescala.company.data.Department;
import br.com.easyescala.company.data.DepartmentRepository;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentService {

    private static final UUID NO_ID = new UUID(0, 0);

    private final DepartmentRepository departments;
    private final EstablishmentService establishmentService;
    private final StructureAudit audit;
    private final Clock clock;

    DepartmentService(DepartmentRepository departments, EstablishmentService establishmentService,
            StructureAudit audit, Clock clock) {
        this.departments = departments;
        this.establishmentService = establishmentService;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional
    public Department create(UUID companyId, UUID establishmentId, String name) {
        var establishment = establishmentService.find(companyId, establishmentId);
        if (establishment.isArchived()) {
            throw StructureErrors.establishmentArchived();
        }
        ensureNameFree(establishmentId, name, NO_ID);
        var department = departments.save(new Department(establishment, name, clock.instant()));
        audit.record("department.created", companyId, department.getId());
        return department;
    }

    @Transactional
    public Department rename(UUID companyId, UUID departmentId, String name) {
        var department = find(companyId, departmentId);
        ensureNameFree(department.getEstablishmentId(), name, departmentId);
        department.rename(name);
        audit.record("department.updated", companyId, departmentId);
        return department;
    }

    Department find(UUID companyId, UUID departmentId) {
        return departments.findByIdAndCompanyId(departmentId, companyId).orElseThrow(NotFoundException::new);
    }

    private void ensureNameFree(UUID establishmentId, String name, UUID excludedId) {
        if (departments.isNameTaken(establishmentId, name.strip(), excludedId)) {
            throw StructureErrors.departmentNameTaken();
        }
    }
}
