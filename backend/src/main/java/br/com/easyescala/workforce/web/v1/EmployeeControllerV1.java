package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import br.com.easyescala.workforce.service.EmployeeDetails;
import br.com.easyescala.workforce.service.EmployeeService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees")
class EmployeeControllerV1 {

    private static final String BASE_PATH = "/api/v1/employees/";

    private final EmployeeService employeeService;

    EmployeeControllerV1(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    ResponseEntity<EmployeeDetailV1> create(@Valid @RequestBody CreateEmployeeRequestV1 body) {
        var details = employeeService.create(scope(), body.toNewEmployee());
        return ResponseEntity.created(URI.create(BASE_PATH + details.employee().getId()))
                .eTag(EntityTag.format(details.employee().getVersion())).body(EmployeeDetailV1.from(details));
    }

    @GetMapping("/{id}")
    ResponseEntity<EmployeeDetailV1> detail(@PathVariable UUID id) {
        return ok(employeeService.detail(scope(), id));
    }

    static ResponseEntity<EmployeeDetailV1> ok(EmployeeDetails details) {
        return ResponseEntity.ok().eTag(EntityTag.format(details.employee().getVersion()))
                .body(EmployeeDetailV1.from(details));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
