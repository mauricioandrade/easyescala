package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.service.DepartmentService;
import br.com.easyescala.company.service.StructureArchiver;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/departments")
class DepartmentControllerV1 {

    private final DepartmentService departmentService;
    private final StructureArchiver archiver;
    private final DepartmentDirectory directory;

    DepartmentControllerV1(DepartmentService departmentService, StructureArchiver archiver,
            DepartmentDirectory directory) {
        this.departmentService = departmentService;
        this.archiver = archiver;
        this.directory = directory;
    }

    @GetMapping
    List<DepartmentOptionV1> listOptions() {
        var scope = scope();
        var options = scope.allDepartments()
                ? directory.listActive(scope.requireCompanyId())
                : directory.listActiveIn(scope.requireCompanyId(), scope.departmentIds());
        return options.stream().map(DepartmentOptionV1::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    DepartmentV1 create(@Valid @RequestBody DepartmentRequestV1 body) {
        return DepartmentV1.from(departmentService.create(companyId(), body.establishmentId(), body.name()));
    }

    @PutMapping("/{id}")
    DepartmentV1 rename(@PathVariable UUID id, @Valid @RequestBody RenameDepartmentRequestV1 body) {
        return DepartmentV1.from(departmentService.rename(companyId(), id, body.name()));
    }

    @PostMapping("/{id}/archive")
    DepartmentV1 archive(@PathVariable UUID id) {
        return DepartmentV1.from(archiver.archiveDepartment(companyId(), id, scope().userId()));
    }

    @PostMapping("/{id}/reactivate")
    DepartmentV1 reactivate(@PathVariable UUID id) {
        return DepartmentV1.from(archiver.reactivateDepartment(companyId(), id));
    }

    private static UUID companyId() {
        return scope().requireCompanyId();
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
