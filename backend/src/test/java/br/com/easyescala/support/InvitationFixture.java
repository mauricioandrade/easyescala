package br.com.easyescala.support;

import br.com.easyescala.identity.InvitationService;
import br.com.easyescala.identity.NewInvitation;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class InvitationFixture {

    private final InvitationService invitationService;
    private final CapturingEmailSender mail;

    InvitationFixture(InvitationService invitationService, CapturingEmailSender mail) {
        this.invitationService = invitationService;
        this.mail = mail;
    }

    public String inviteAndReadToken(UUID companyId, String email) {
        var before = mail.sentTo(email).size();
        TenantContext.runAsSystem(() -> invitationService.invite(
                new NewInvitation(companyId, "Joana Souza", email, Role.COMPANY_ADMIN), null));
        return InvitationTokens.awaitLinkToken(mail, email, before + 1);
    }
}
