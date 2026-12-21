package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.service.AuthService;
import br.com.easyescala.identity.service.InvitationAcceptanceService;
import br.com.easyescala.identity.service.InvitationAcceptanceService.AcceptCommand;
import br.com.easyescala.identity.web.SessionAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/invitations")
class PublicInvitationControllerV1 {

    private final InvitationAcceptanceService acceptanceService;
    private final AuthService authService;

    PublicInvitationControllerV1(InvitationAcceptanceService acceptanceService, AuthService authService) {
        this.acceptanceService = acceptanceService;
        this.authService = authService;
    }

    @GetMapping("/{token}")
    InvitationPreviewV1 preview(@PathVariable String token) {
        var preview = acceptanceService.preview(token);
        var legal = acceptanceService.currentVersions();
        return new InvitationPreviewV1(preview.companyName(), preview.inviteeName(), preview.existingAccount(),
                legal.termsVersion(), legal.privacyVersion());
    }

    @PostMapping("/{token}/accept")
    SessionV1 accept(@PathVariable String token, @Valid @RequestBody AcceptInvitationRequestV1 body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        var sessionUserId = session == null ? null : SessionAttributes.userId(session).orElse(null);
        var result = acceptanceService.accept(token, new AcceptCommand(body.password(), body.acceptTerms(),
                body.termsVersion(), body.privacyVersion(), sessionUserId));
        SessionAttributes.startSession(request, result.userId(), result.activeCompanyId());
        return SessionV1.from(authService.session(result.userId(), result.activeCompanyId()));
    }
}
