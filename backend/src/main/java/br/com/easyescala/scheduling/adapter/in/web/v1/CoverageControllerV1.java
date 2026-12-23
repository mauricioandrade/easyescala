package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.ManageCoverageUseCase;
import br.com.easyescala.scheduling.application.port.in.ManageCoverageUseCase.CoverageChange;
import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/coverage-requirements")
class CoverageControllerV1 {

    private static final int MAX_SHIFTS = 100;

    private final ManageCoverageUseCase coverage;

    CoverageControllerV1(ManageCoverageUseCase coverage) {
        this.coverage = coverage;
    }

    @GetMapping
    ResponseEntity<List<CoverageRequirementV1>> get(@RequestParam UUID departmentId) {
        return withTag(coverage.get(scope(), departmentId));
    }

    @PutMapping
    ResponseEntity<List<CoverageRequirementV1>> replace(@RequestParam UUID departmentId,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @RequestBody @Size(max = MAX_SHIFTS) List<@Valid CoverageRequirementV1> body) {
        var requested = new DepartmentCoverage(departmentId,
                body.stream().map(CoverageRequirementV1::toRequirement).toList());
        return withTag(coverage.replace(scope(), new CoverageChange(EntityTag.parseRequired(ifMatch), requested)));
    }

    private static ResponseEntity<List<CoverageRequirementV1>> withTag(DepartmentCoverage saved) {
        var body = saved.requirements().stream().map(CoverageRequirementV1::from).toList();
        return ResponseEntity.ok().eTag(EntityTag.format(saved.fingerprint())).body(body);
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
