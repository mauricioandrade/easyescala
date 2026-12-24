package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.PublishScheduleUseCase;
import br.com.easyescala.scheduling.application.port.in.ScheduleRefusedException;
import br.com.easyescala.scheduling.application.port.in.ScheduleRefusedException.Reason;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.EventPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.domain.MonthlySchedule.Publication;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class SchedulePublishService implements PublishScheduleUseCase {

    private final ScheduleOpener opener;
    private final ScheduleRepositoryPort schedules;
    private final ScheduleViewer viewer;
    private final AuditPort audit;
    private final EventPort events;
    private final Clock clock;

    SchedulePublishService(ScheduleOpener opener, ScheduleRepositoryPort schedules, ScheduleViewer viewer,
            AuditPort audit, EventPort events, Clock clock) {
        this.opener = opener;
        this.schedules = schedules;
        this.viewer = viewer;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Override
    public ScheduleView publish(AccessScope scope, PublishRequest request) {
        var companyId = scope.requireCompanyId();
        var open = opener.openDraft(scope, request.schedule(), request.expectedVersion());
        var view = viewer.view(companyId, open.month(), open.schedule());
        requireAccepted(view.violations(), request.acknowledged());
        var publication = new Publication(clock.instant(), scope.userId());
        var published = schedules.publish(companyId, open.schedule().publish(publication), view.violations());
        audit.record("schedule.published", companyId, published.id());
        events.schedulePublished(companyId, published);
        return viewer.withPublisher(view.withSchedule(published));
    }

    private static void requireAccepted(List<Violation> violations, Set<String> acknowledged) {
        refuseIfAny(Reason.BLOCKING_VIOLATION, violations, violation -> violation.severity() == Severity.BLOCKING);
        refuseIfAny(Reason.WARNINGS_NOT_ACKNOWLEDGED, violations,
                violation -> violation.severity() == Severity.LEGAL_WARNING && !violation.known()
                        && !acknowledged.contains(violation.key().value()));
    }

    private static void refuseIfAny(Reason reason, List<Violation> violations, Predicate<Violation> condition) {
        var refused = violations.stream().filter(condition).toList();
        if (!refused.isEmpty()) {
            throw new ScheduleRefusedException(reason, refused);
        }
    }
}
