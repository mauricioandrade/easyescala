package br.com.easyescala.identity.service;

import br.com.easyescala.identity.InvitationIssued;
import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.privacy.EmailMasker;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class InvitationNotifier {

    private final ApplicationEventPublisher events;
    private final AuditLog auditLog;

    InvitationNotifier(ApplicationEventPublisher events, AuditLog auditLog) {
        this.events = events;
        this.auditLog = auditLog;
    }

    public void issue(Invitation invitation, String auditType) {
        audit(invitation, auditType);
        events.publishEvent(new InvitationIssued(invitation.getId()));
    }

    public void audit(Invitation invitation, String type) {
        auditLog.record(AuditEntry.of(type, invitation.getId(), Map.of("email", EmailMasker.mask(invitation.getEmail()),
                "role", invitation.getRole().name())).forCompany(invitation.getCompanyId()));
    }
}
