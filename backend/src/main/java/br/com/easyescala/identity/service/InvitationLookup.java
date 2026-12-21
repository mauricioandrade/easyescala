package br.com.easyescala.identity.service;

import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.security.TokenGenerator;
import java.time.Clock;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class InvitationLookup {

    private final InvitationRepository invitations;
    private final UserRepository users;
    private final CompanyDirectory companyDirectory;
    private final Clock clock;

    InvitationLookup(InvitationRepository invitations, UserRepository users, CompanyDirectory companyDirectory,
            Clock clock) {
        this.invitations = invitations;
        this.users = users;
        this.companyDirectory = companyDirectory;
        this.clock = clock;
    }

    @Transactional(noRollbackFor = BusinessException.class)
    InvitationPreview preview(String rawToken) {
        var invitation = usable(rawToken);
        var existingAccount = users.findByEmail(invitation.getEmail()).isPresent();
        var companyName = companyDirectory.findName(invitation.getCompanyId()).orElse("");
        return new InvitationPreview(companyName, invitation.getName(), existingAccount);
    }

    Invitation usable(String rawToken) {
        var invitation = invitations.findByTokenHash(TokenGenerator.hash(rawToken))
                .filter(found -> found.getStatus() == InvitationStatus.PENDING)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "invitation-invalid",
                        "Este convite não é válido. Peça um novo convite ao administrador da empresa."));
        var now = clock.instant();
        if (invitation.isExpired(now)) {
            invitation.expire(now);
            throw new ExpiredInvitationException();
        }
        return invitation;
    }

    record InvitationPreview(String companyName, String inviteeName, boolean existingAccount) {
    }

    static final class ExpiredInvitationException extends BusinessException {

        ExpiredInvitationException() {
            super(HttpStatus.GONE, "invitation-expired",
                    "Este convite expirou. Peça um novo convite ao administrador da empresa.");
        }
    }
}
