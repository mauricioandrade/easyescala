package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.ManagePatternsUseCase;
import br.com.easyescala.scheduling.application.port.in.ManagePatternsUseCase.PatternChange;
import br.com.easyescala.scheduling.domain.SchedulePattern;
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
@RequestMapping("/api/v1/schedule-patterns")
class PatternControllerV1 {

    private final ManagePatternsUseCase patterns;

    PatternControllerV1(ManagePatternsUseCase patterns) {
        this.patterns = patterns;
    }

    @GetMapping
    List<PatternV1> list(@RequestParam(defaultValue = "ACTIVE") StatusFilter status) {
        return patterns.list(companyId(), status == StatusFilter.ARCHIVED).stream().map(PatternV1::from).toList();
    }

    @GetMapping("/templates")
    List<PatternTemplateV1> templates() {
        return patterns.templates().stream().map(PatternTemplateV1::from).toList();
    }

    @PostMapping
    ResponseEntity<PatternV1> create(@Valid @RequestBody PatternRequestV1 body) {
        return withTag(HttpStatus.CREATED, patterns.create(companyId(), body.toDefinition()));
    }

    @PutMapping("/{id}")
    ResponseEntity<PatternV1> update(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody PatternRequestV1 body) {
        var change = new PatternChange(id, EntityTag.parseRequired(ifMatch), body.toDefinition());
        return withTag(HttpStatus.OK, patterns.update(companyId(), change));
    }

    @PostMapping("/{id}/archive")
    ResponseEntity<PatternV1> archive(@PathVariable UUID id) {
        return withTag(HttpStatus.OK, patterns.archive(companyId(), id));
    }

    @PostMapping("/{id}/reactivate")
    ResponseEntity<PatternV1> reactivate(@PathVariable UUID id) {
        return withTag(HttpStatus.OK, patterns.reactivate(companyId(), id));
    }

    private static ResponseEntity<PatternV1> withTag(HttpStatus status, SchedulePattern pattern) {
        return ResponseEntity.status(status).eTag(EntityTag.format(pattern.version())).body(PatternV1.from(pattern));
    }

    private static UUID companyId() {
        return TenantContext.scope().orElseThrow().requireCompanyId();
    }
}
