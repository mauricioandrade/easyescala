package br.com.easyescala.identity.service;

import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.shared.security.TokenGenerator;
import br.com.easyescala.shared.tenant.Role;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class InvitationTokenIssuer {

    static final Duration VALIDITY = Duration.ofHours(72);

    private final InvitationRepository invitations;
    private final CompanyDirectory companyDirectory;
    private final TokenGenerator tokenGenerator;
    private final Clock clock;

    InvitationTokenIssuer(InvitationRepository invitations, CompanyDirectory companyDirectory,
            TokenGenerator tokenGenerator, Clock clock) {
        this.invitations = invitations;
        this.companyDirectory = companyDirectory;
        this.tokenGenerator = tokenGenerator;
        this.clock = clock;
    }

    @Transactional
    Optional<IssuedInvitation> issue(UUID invitationId) {
        return invitations.findById(invitationId)
                .filter(invitation -> invitation.getStatus() == InvitationStatus.PENDING)
                .map(invitation -> {
                    var token = tokenGenerator.generate();
                    var now = clock.instant();
                    invitation.issueToken(token.hash(), now.plus(VALIDITY), now);
                    var companyName = companyDirectory.findName(invitation.getCompanyId()).orElse("");
                    return new IssuedInvitation(invitation.getEmail(), invitation.getName(), companyName, token.raw(),
                            invitation.getRole());
                });
    }

    record IssuedInvitation(String email, String name, String companyName, String rawToken, Role role) {
    }
}
