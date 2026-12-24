package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.AssignPatternUseCase.NewAssignment;
import br.com.easyescala.scheduling.application.port.in.PreviewAssignmentUseCase;
import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.domain.preview.AssignmentPreview;
import br.com.easyescala.scheduling.domain.preview.PreviewWindow;
import br.com.easyescala.scheduling.domain.rule.RuleEngine;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class AssignmentPreviewService implements PreviewAssignmentUseCase {

    private final RosterPort roster;
    private final AssignmentFactory factory;
    private final AssignmentPreviewer previewer;
    private final RuleEngine ruleEngine;

    AssignmentPreviewService(RosterPort roster, AssignmentFactory factory, AssignmentPreviewer previewer,
            RuleEngine ruleEngine) {
        this.roster = roster;
        this.factory = factory;
        this.previewer = previewer;
        this.ruleEngine = ruleEngine;
    }

    @Override
    public AssignmentPreview preview(AccessScope scope, NewAssignment request) {
        var departmentId = roster.findWritableDepartment(scope, request.employeeId())
                .orElseThrow(NotFoundException::new);
        var companyId = scope.requireCompanyId();
        var context = previewer.contextOf(companyId, departmentId, factory.create(companyId, request));
        return AssignmentPreview.of(context, new PreviewWindow(request.validFrom()), ruleEngine);
    }
}
