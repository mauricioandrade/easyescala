package br.com.easyescala.company.service;

import br.com.easyescala.company.DepartmentArchived;
import br.com.easyescala.company.DepartmentUsage;
import br.com.easyescala.company.data.Department;
import br.com.easyescala.company.data.DepartmentRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
class StructureArchiveSupport {

    private final DepartmentRepository departments;
    private final DepartmentUsage usage;
    private final ApplicationEventPublisher events;
    private final StructureAudit audit;
    private final Clock clock;

    StructureArchiveSupport(DepartmentRepository departments, DepartmentUsage usage,
            ApplicationEventPublisher events, StructureAudit audit, Clock clock) {
        this.departments = departments;
        this.usage = usage;
        this.events = events;
        this.audit = audit;
        this.clock = clock;
    }

    void ensureCanArchive(UUID companyId, List<Department> toArchive, String blockedType) {
        var blocking = toArchive.stream().mapToLong(department -> usage.countBlockingEmployees(department.getId()))
                .sum();
        if (blocking > 0) {
            throw StructureErrors.hasActiveEmployees(blockedType, blocking);
        }
        if (departments.countByCompanyIdAndArchivedAtIsNull(companyId) <= toArchive.size()) {
            throw StructureErrors.lastActiveDepartment();
        }
    }

    void archive(Department department, UUID actorId) {
        department.archive(actorId, now());
        audit("department.archived", department.getCompanyId(), department.getId());
        events.publishEvent(new DepartmentArchived(department.getCompanyId(), department.getId()));
    }

    void audit(String type, UUID companyId, UUID targetId) {
        audit.record(type, companyId, targetId);
    }

    Instant now() {
        return clock.instant();
    }
}
