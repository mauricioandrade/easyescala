package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import br.com.easyescala.shared.web.PageResponse;
import br.com.easyescala.workforce.service.EmployeeDetails;
import br.com.easyescala.workforce.service.EmployeeListFilter;
import br.com.easyescala.workforce.service.EmployeeQueryService;
import br.com.easyescala.workforce.service.EmployeeService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees")
class EmployeeControllerV1 {

    private static final String BASE_PATH = "/api/v1/employees/";
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final EmployeeService employeeService;
    private final EmployeeQueryService queryService;

    EmployeeControllerV1(EmployeeService employeeService, EmployeeQueryService queryService) {
        this.employeeService = employeeService;
        this.queryService = queryService;
    }

    @GetMapping
    PageResponse<EmployeeSummaryV1> list(@RequestParam(required = false) String q,
            @RequestParam(required = false) UUID establishmentId, @RequestParam(required = false) UUID departmentId,
            @RequestParam(defaultValue = "CURRENT") EmployeeListFilter.Status status,
            @PageableDefault(size = DEFAULT_PAGE_SIZE) Pageable pageable) {
        var filter = new EmployeeListFilter(q, establishmentId, departmentId, status);
        return PageResponse.from(queryService.list(scope(), filter, pageable), EmployeeSummaryV1::from);
    }

    @GetMapping("/job-titles")
    List<String> jobTitles(@RequestParam(required = false) String q) {
        return queryService.jobTitles(scope(), q);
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

    @PutMapping("/{id}")
    ResponseEntity<EmployeeDetailV1> update(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody UpdateEmployeeRequestV1 body) {
        var expectedVersion = EntityTag.parseRequired(ifMatch);
        return ok(employeeService.update(scope(), id, body.toChange(expectedVersion)));
    }

    static ResponseEntity<EmployeeDetailV1> ok(EmployeeDetails details) {
        return ResponseEntity.ok().eTag(EntityTag.format(details.employee().getVersion()))
                .body(EmployeeDetailV1.from(details));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
