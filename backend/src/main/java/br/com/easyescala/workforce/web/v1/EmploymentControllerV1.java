package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import br.com.easyescala.workforce.service.EmployeeDismissalService;
import br.com.easyescala.workforce.service.EmployeeReadmissionService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees/{id}")
class EmploymentControllerV1 {

    private final EmployeeDismissalService dismissals;
    private final EmployeeReadmissionService readmissions;

    EmploymentControllerV1(EmployeeDismissalService dismissals, EmployeeReadmissionService readmissions) {
        this.dismissals = dismissals;
        this.readmissions = readmissions;
    }

    @PostMapping("/dismissal")
    ResponseEntity<EmployeeDetailV1> dismiss(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody DismissalRequestV1 body) {
        var expectedVersion = EntityTag.parseRequired(ifMatch);
        return EmployeeControllerV1.ok(dismissals.dismiss(scope(), id, body.toDismissal(expectedVersion)));
    }

    @DeleteMapping("/dismissal")
    ResponseEntity<EmployeeDetailV1> cancelDismissal(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch) {
        var expectedVersion = EntityTag.parseRequired(ifMatch);
        return EmployeeControllerV1.ok(dismissals.cancelDismissal(scope(), id, expectedVersion));
    }

    @PostMapping("/readmission")
    ResponseEntity<EmployeeDetailV1> readmit(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody ReadmissionRequestV1 body) {
        var expectedVersion = EntityTag.parseRequired(ifMatch);
        return EmployeeControllerV1.ok(readmissions.readmit(scope(), id, body.toReadmission(expectedVersion)));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
