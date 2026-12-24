package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.adapter.in.web.v1.KnownWarningV1.CreatedWarningV1;
import br.com.easyescala.scheduling.application.port.in.KnownWarningsUseCase;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/known-warnings")
class KnownWarningControllerV1 {

    private final KnownWarningsUseCase knownWarnings;

    KnownWarningControllerV1(KnownWarningsUseCase knownWarnings) {
        this.knownWarnings = knownWarnings;
    }

    @GetMapping
    List<KnownWarningV1> list(@RequestParam UUID departmentId) {
        return knownWarnings.list(scope(), departmentId).stream().map(KnownWarningV1::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreatedWarningV1 create(@Valid @RequestBody KnownWarningRequestV1 body) {
        return new CreatedWarningV1(knownWarnings.create(scope(), body.toNewWarning()).warning().id());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@PathVariable UUID id) {
        knownWarnings.revoke(scope(), id);
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
