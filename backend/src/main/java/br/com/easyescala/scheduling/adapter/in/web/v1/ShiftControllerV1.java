package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.ManageShiftsUseCase;
import br.com.easyescala.scheduling.application.port.in.ManageShiftsUseCase.ShiftChange;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/shifts")
class ShiftControllerV1 {

    private final ManageShiftsUseCase shifts;

    ShiftControllerV1(ManageShiftsUseCase shifts) {
        this.shifts = shifts;
    }

    @GetMapping
    List<ShiftV1> list(@RequestParam(defaultValue = "ACTIVE") ShiftStatusFilter status) {
        return shifts.list(companyId(), status == ShiftStatusFilter.ARCHIVED).stream().map(ShiftV1::from).toList();
    }

    @PostMapping
    ResponseEntity<ShiftV1> create(@Valid @RequestBody ShiftRequestV1 body) {
        return withTag(HttpStatus.CREATED, shifts.create(companyId(), body.toDefinition()));
    }

    @PutMapping("/{id}")
    ResponseEntity<ShiftV1> update(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody ShiftRequestV1 body) {
        var change = new ShiftChange(id, EntityTag.parseRequired(ifMatch), body.toDefinition());
        return withTag(HttpStatus.OK, shifts.update(companyId(), change));
    }

    @PostMapping("/{id}/archive")
    ResponseEntity<ShiftV1> archive(@PathVariable UUID id) {
        return withTag(HttpStatus.OK, shifts.archive(companyId(), id));
    }

    @PostMapping("/{id}/reactivate")
    ResponseEntity<ShiftV1> reactivate(@PathVariable UUID id) {
        return withTag(HttpStatus.OK, shifts.reactivate(companyId(), id));
    }

    private static ResponseEntity<ShiftV1> withTag(HttpStatus status, Shift shift) {
        return ResponseEntity.status(status).eTag(EntityTag.format(shift.version())).body(ShiftV1.from(shift));
    }

    private static UUID companyId() {
        return TenantContext.scope().orElseThrow().requireCompanyId();
    }
}
