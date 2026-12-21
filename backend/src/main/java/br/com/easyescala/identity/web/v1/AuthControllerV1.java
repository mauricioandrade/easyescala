package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.service.AuthService;
import br.com.easyescala.identity.service.PasswordChangeService;
import br.com.easyescala.identity.service.PasswordChangeService.PasswordChange;
import br.com.easyescala.identity.web.SessionAttributes;
import br.com.easyescala.shared.error.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
class AuthControllerV1 {

    private final AuthService authService;
    private final PasswordChangeService passwordChangeService;

    AuthControllerV1(AuthService authService, PasswordChangeService passwordChangeService) {
        this.authService = authService;
        this.passwordChangeService = passwordChangeService;
    }

    @GetMapping("/session")
    SessionV1 session(HttpSession session) {
        return SessionV1.from(authService.session(userId(session), SessionAttributes.activeCompanyId(session)));
    }

    @PostMapping("/login")
    SessionV1 login(@Valid @RequestBody LoginRequestV1 body, HttpServletRequest request) {
        var result = authService.login(body.email(), body.password());
        SessionAttributes.startSession(request, result.userId(), result.activeCompanyId());
        return SessionV1.from(authService.session(result.userId(), result.activeCompanyId()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }

    @PutMapping("/active-company")
    SessionV1 switchCompany(@Valid @RequestBody ActiveCompanyRequestV1 body, HttpSession session) {
        var userId = userId(session);
        authService.requireActiveMembership(userId, body.companyId());
        SessionAttributes.setActiveCompany(session, body.companyId());
        return SessionV1.from(authService.session(userId, body.companyId()));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changePassword(@Valid @RequestBody ChangePasswordRequestV1 body, HttpSession session) {
        passwordChangeService.changePassword(userId(session),
                new PasswordChange(body.currentPassword(), body.newPassword(), session.getId()));
    }

    private static UUID userId(HttpSession session) {
        return SessionAttributes.userId(session).orElseThrow(NotFoundException::new);
    }
}
