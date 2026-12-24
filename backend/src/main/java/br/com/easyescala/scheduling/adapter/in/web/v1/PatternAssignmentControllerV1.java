package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.AssignPatternUseCase;
import br.com.easyescala.scheduling.application.port.in.PreviewAssignmentUseCase;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees/{employeeId}/pattern-assignments")
class PatternAssignmentControllerV1 {

    private final AssignPatternUseCase assignments;
    private final PreviewAssignmentUseCase previews;

    PatternAssignmentControllerV1(AssignPatternUseCase assignments, PreviewAssignmentUseCase previews) {
        this.assignments = assignments;
        this.previews = previews;
    }

    @GetMapping
    List<PatternAssignmentV1> history(@PathVariable UUID employeeId) {
        return assignments.history(scope(), employeeId).stream().map(PatternAssignmentV1::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PatternAssignmentV1 assign(@PathVariable UUID employeeId, @Valid @RequestBody PatternAssignmentRequestV1 body) {
        return PatternAssignmentV1.from(assignments.assign(scope(), body.toNewAssignment(employeeId)));
    }

    @PostMapping("/preview")
    AssignmentPreviewV1 preview(@PathVariable UUID employeeId, @Valid @RequestBody PatternAssignmentRequestV1 body) {
        return AssignmentPreviewV1.from(previews.preview(scope(), body.toNewAssignment(employeeId)));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
