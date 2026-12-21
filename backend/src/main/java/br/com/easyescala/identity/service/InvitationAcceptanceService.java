package br.com.easyescala.identity.service;

import br.com.easyescala.identity.service.InvitationTransactions.Acceptance;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.TenantContext;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class InvitationAcceptanceService {

    private final InvitationLookup lookup;
    private final InvitationTransactions transactions;
    private final LegalProperties legal;

    InvitationAcceptanceService(InvitationLookup lookup, InvitationTransactions transactions, LegalProperties legal) {
        this.lookup = lookup;
        this.transactions = transactions;
        this.legal = legal;
    }

    public Preview preview(String rawToken) {
        var preview = TenantContext.runAsSystem(() -> lookup.preview(rawToken));
        return new Preview(preview.companyName(), preview.inviteeName(), preview.existingAccount());
    }

    public LoginResult accept(String rawToken, AcceptCommand command) {
        if (!command.acceptTerms()) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "terms-not-accepted",
                    "Para continuar, aceite os termos de uso e a política de privacidade.");
        }
        var acceptedCurrent = legal.termsVersion().equals(command.termsVersion())
                && legal.privacyVersion().equals(command.privacyVersion());
        if (!acceptedCurrent) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "outdated-terms-version",
                    "Os termos foram atualizados. Recarregue a página e leia a versão atual.");
        }
        var acceptance = new Acceptance(command.password(), command.termsVersion(), command.privacyVersion(),
                command.sessionUserId());
        var accepted = TenantContext.runAsSystem(() -> transactions.accept(rawToken, acceptance));
        return new LoginResult(accepted.userId(), accepted.companyId());
    }

    public LegalProperties currentVersions() {
        return legal;
    }

    public record Preview(String companyName, String inviteeName, boolean existingAccount) {
    }

    public record AcceptCommand(String password, boolean acceptTerms, String termsVersion, String privacyVersion,
            UUID sessionUserId) {
    }
}
