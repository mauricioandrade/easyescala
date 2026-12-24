package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.AssignPatternUseCase;
import br.com.easyescala.scheduling.application.port.out.AssignmentRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.AssignmentRepositoryPort.EmployeeRef;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class PatternAssignmentService implements AssignPatternUseCase {

    private final AssignmentRepositoryPort assignments;
    private final RosterPort roster;
    private final AssignmentFactory factory;
    private final AuditPort audit;

    PatternAssignmentService(AssignmentRepositoryPort assignments, RosterPort roster, AssignmentFactory factory,
            AuditPort audit) {
        this.assignments = assignments;
        this.roster = roster;
        this.factory = factory;
        this.audit = audit;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatternAssignment> history(AccessScope scope, UUID employeeId) {
        if (!roster.isReadable(scope, employeeId)) {
            throw new NotFoundException();
        }
        return assignments.findByEmployees(scope.requireCompanyId(), List.of(employeeId));
    }

    @Override
    public PatternAssignment assign(AccessScope scope, NewAssignment request) {
        if (!roster.isWritable(scope, request.employeeId())) {
            throw new NotFoundException();
        }
        var companyId = scope.requireCompanyId();
        var assignment = factory.create(companyId, request);
        assignments.endBefore(new EmployeeRef(companyId, request.employeeId()), request.validFrom());
        assignments.add(scope, assignment);
        audit.record("pattern-assignment.created", companyId, assignment.id());
        return assignment;
    }
}
