package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.EditScheduleUseCase;
import br.com.easyescala.scheduling.application.port.in.EditScheduleUseCase.Edition;
import br.com.easyescala.scheduling.application.port.in.GenerateScheduleUseCase;
import br.com.easyescala.scheduling.application.port.in.GenerateScheduleUseCase.Regeneration;
import br.com.easyescala.scheduling.application.port.in.PublishScheduleUseCase;
import br.com.easyescala.scheduling.application.port.in.PublishScheduleUseCase.PublishRequest;
import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.in.ViewScheduleUseCase;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.EntityTag;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/schedules/{departmentId}/{month}")
class ScheduleControllerV1 {

    private final ViewScheduleUseCase viewSchedule;
    private final GenerateScheduleUseCase generateSchedule;
    private final EditScheduleUseCase editSchedule;
    private final PublishScheduleUseCase publishSchedule;

    ScheduleControllerV1(ViewScheduleUseCase viewSchedule, GenerateScheduleUseCase generateSchedule,
            EditScheduleUseCase editSchedule, PublishScheduleUseCase publishSchedule) {
        this.viewSchedule = viewSchedule;
        this.generateSchedule = generateSchedule;
        this.editSchedule = editSchedule;
        this.publishSchedule = publishSchedule;
    }

    @GetMapping
    ResponseEntity<ScheduleGridV1> get(@PathVariable UUID departmentId, @PathVariable YearMonth month) {
        return withTag(HttpStatus.OK, viewSchedule.view(scope(), new ScheduleRef(departmentId, month)));
    }

    @PostMapping("/generate")
    ResponseEntity<ScheduleGridV1> generate(@PathVariable UUID departmentId, @PathVariable YearMonth month) {
        return withTag(HttpStatus.CREATED, generateSchedule.generate(scope(), new ScheduleRef(departmentId, month)));
    }

    @PostMapping("/regenerate")
    ResponseEntity<ScheduleGridV1> regenerate(@PathVariable UUID departmentId, @PathVariable YearMonth month,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody RegenerateScheduleRequestV1 body) {
        var request = new Regeneration(new ScheduleRef(departmentId, month), EntityTag.parseRequired(ifMatch),
                body.employeeIds());
        return withTag(HttpStatus.OK, generateSchedule.regenerate(scope(), request));
    }

    @PatchMapping("/days")
    ResponseEntity<ScheduleGridV1> edit(@PathVariable UUID departmentId, @PathVariable YearMonth month,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody EditDaysRequestV1 body) {
        var request = new Edition(new ScheduleRef(departmentId, month), EntityTag.parseRequired(ifMatch),
                body.toChanges());
        return withTag(HttpStatus.OK, editSchedule.edit(scope(), request));
    }

    @PostMapping("/publish")
    ResponseEntity<ScheduleGridV1> publish(@PathVariable UUID departmentId, @PathVariable YearMonth month,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody PublishScheduleRequestV1 body) {
        var request = new PublishRequest(new ScheduleRef(departmentId, month), EntityTag.parseRequired(ifMatch),
                body.acknowledged());
        return withTag(HttpStatus.OK, publishSchedule.publish(scope(), request));
    }

    private static ResponseEntity<ScheduleGridV1> withTag(HttpStatus status, ScheduleView view) {
        return ResponseEntity.status(status).eTag(EntityTag.format(view.schedule().version()))
                .body(ScheduleGridMapperV1.toGrid(view));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
