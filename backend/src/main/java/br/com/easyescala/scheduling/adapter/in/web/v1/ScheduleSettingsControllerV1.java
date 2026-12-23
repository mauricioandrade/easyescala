package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.ManageSettingsUseCase;
import br.com.easyescala.scheduling.domain.ScheduleSettings;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/schedule-settings")
class ScheduleSettingsControllerV1 {

    private final ManageSettingsUseCase settings;

    ScheduleSettingsControllerV1(ManageSettingsUseCase settings) {
        this.settings = settings;
    }

    @GetMapping
    ResponseEntity<ScheduleSettingsV1> get() {
        return withTag(settings.get(companyId()));
    }

    @PutMapping
    ResponseEntity<ScheduleSettingsV1> update(
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody ScheduleSettingsV1 body) {
        return withTag(settings.update(companyId(), body.toSettings(EntityTag.parseRequired(ifMatch))));
    }

    private static ResponseEntity<ScheduleSettingsV1> withTag(ScheduleSettings saved) {
        return ResponseEntity.ok().eTag(EntityTag.format(saved.version())).body(ScheduleSettingsV1.from(saved));
    }

    private static UUID companyId() {
        return TenantContext.scope().orElseThrow().requireCompanyId();
    }
}
