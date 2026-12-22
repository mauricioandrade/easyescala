package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.service.ArchiveFilter;
import br.com.easyescala.company.service.EstablishmentService;
import br.com.easyescala.company.service.StructureArchiver;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.PageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/establishments")
class EstablishmentControllerV1 {

    private final EstablishmentService establishmentService;
    private final StructureArchiver archiver;

    EstablishmentControllerV1(EstablishmentService establishmentService, StructureArchiver archiver) {
        this.establishmentService = establishmentService;
        this.archiver = archiver;
    }

    @GetMapping
    PageResponse<EstablishmentV1> list(@RequestParam(defaultValue = "ACTIVE") ArchiveFilter status,
            @PageableDefault(sort = "name") Pageable pageable) {
        return PageResponse.from(establishmentService.list(companyId(), status, pageable), EstablishmentV1::from);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EstablishmentV1 create(@Valid @RequestBody EstablishmentRequestV1 body) {
        return EstablishmentV1.from(establishmentService.create(companyId(), body.toData()));
    }

    @PutMapping("/{id}")
    EstablishmentV1 update(@PathVariable UUID id, @Valid @RequestBody EstablishmentRequestV1 body) {
        return EstablishmentV1.from(establishmentService.update(companyId(), id, body.toData()));
    }

    @PostMapping("/{id}/archive")
    EstablishmentV1 archive(@PathVariable UUID id) {
        return EstablishmentV1.from(archiver.archiveEstablishment(companyId(), id, scope().userId()));
    }

    @PostMapping("/{id}/reactivate")
    EstablishmentV1 reactivate(@PathVariable UUID id) {
        return EstablishmentV1.from(archiver.reactivateEstablishment(companyId(), id));
    }

    private static UUID companyId() {
        return scope().requireCompanyId();
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
