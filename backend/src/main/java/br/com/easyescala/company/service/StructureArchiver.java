package br.com.easyescala.company.service;

import br.com.easyescala.company.data.Department;
import br.com.easyescala.company.data.DepartmentRepository;
import br.com.easyescala.company.data.EstablishmentRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StructureArchiver {

    private final EstablishmentService establishmentService;
    private final DepartmentService departmentService;
    private final EstablishmentRepository establishments;
    private final DepartmentRepository departments;
    private final StructureArchiveSupport support;

    StructureArchiver(EstablishmentService establishmentService, DepartmentService departmentService,
            EstablishmentRepository establishments, DepartmentRepository departments,
            StructureArchiveSupport support) {
        this.establishmentService = establishmentService;
        this.departmentService = departmentService;
        this.establishments = establishments;
        this.departments = departments;
        this.support = support;
    }

    @Transactional
    public EstablishmentDetails archiveEstablishment(UUID companyId, UUID establishmentId, UUID actorId) {
        var establishment = establishmentService.find(companyId, establishmentId);
        if (establishment.isArchived()) {
            return establishmentService.details(establishment);
        }
        if (establishments.countByCompanyIdAndArchivedAtIsNull(companyId) <= 1) {
            throw StructureErrors.lastActiveEstablishment();
        }
        var active = departments.findByEstablishmentIdAndArchivedAtIsNull(establishmentId);
        support.ensureCanArchive(companyId, active, "establishment-has-active-employees");
        active.forEach(department -> support.archive(department, actorId));
        establishment.archive(actorId, support.now());
        support.audit("establishment.archived", companyId, establishmentId);
        return establishmentService.details(establishment);
    }

    @Transactional
    public EstablishmentDetails reactivateEstablishment(UUID companyId, UUID establishmentId) {
        var establishment = establishmentService.find(companyId, establishmentId);
        if (establishment.isArchived()) {
            establishment.reactivate();
            support.audit("establishment.reactivated", companyId, establishmentId);
        }
        return establishmentService.details(establishment);
    }

    @Transactional
    public Department archiveDepartment(UUID companyId, UUID departmentId, UUID actorId) {
        var department = departmentService.find(companyId, departmentId);
        if (!department.isArchived()) {
            support.ensureCanArchive(companyId, List.of(department), "department-has-active-employees");
            support.archive(department, actorId);
        }
        return department;
    }

    @Transactional
    public Department reactivateDepartment(UUID companyId, UUID departmentId) {
        var department = departmentService.find(companyId, departmentId);
        if (!department.isArchived()) {
            return department;
        }
        if (establishmentService.find(companyId, department.getEstablishmentId()).isArchived()) {
            throw StructureErrors.establishmentArchived();
        }
        department.reactivate();
        support.audit("department.reactivated", companyId, departmentId);
        return department;
    }
}
