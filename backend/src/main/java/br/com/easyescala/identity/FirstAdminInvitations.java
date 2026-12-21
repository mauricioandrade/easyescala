package br.com.easyescala.identity;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FirstAdminInvitations {

    private final InvitationRepository invitations;
    private final InvitationService invitationService;
    private final Clock clock;

    FirstAdminInvitations(InvitationRepository invitations, InvitationService invitationService, Clock clock) {
        this.invitations = invitations;
        this.invitationService = invitationService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Map<UUID, AdminInvitation> findForCompanies(Collection<UUID> companyIds) {
        if (companyIds.isEmpty()) {
            return Map.of();
        }
        var now = clock.instant();
        return invitations.findFirstOfCompanies(companyIds).stream()
                .collect(Collectors.toMap(Invitation::getCompanyId,
                        invitation -> AdminInvitation.from(InvitationView.from(invitation, now)),
                        (first, second) -> first));
    }

    @Transactional(readOnly = true)
    public Optional<AdminInvitation> find(UUID companyId) {
        return Optional.ofNullable(findForCompanies(List.of(companyId)).get(companyId));
    }

    @Transactional
    public AdminInvitation resend(UUID companyId) {
        var first = find(companyId).orElseThrow(NotFoundException::new);
        return AdminInvitation.from(invitationService.resend(companyId, first.id()));
    }
}
