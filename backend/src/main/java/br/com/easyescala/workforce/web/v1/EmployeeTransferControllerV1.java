package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import br.com.easyescala.workforce.service.EmployeeTransferService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees/{id}/transfers")
class EmployeeTransferControllerV1 {

    private final EmployeeTransferService transferService;

    EmployeeTransferControllerV1(EmployeeTransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    ResponseEntity<EmployeeDetailV1> transfer(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody TransferRequestV1 body) {
        var expectedVersion = EntityTag.parseRequired(ifMatch);
        var details = transferService.transfer(scope(), id, body.toTransfer(expectedVersion));
        return ResponseEntity.status(HttpStatus.CREATED).eTag(EntityTag.format(details.employee().getVersion()))
                .body(EmployeeDetailV1.from(details));
    }

    @DeleteMapping("/pending")
    ResponseEntity<EmployeeDetailV1> cancelPending(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch) {
        var expectedVersion = EntityTag.parseRequired(ifMatch);
        return EmployeeControllerV1.ok(transferService.cancelPending(scope(), id, expectedVersion));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
