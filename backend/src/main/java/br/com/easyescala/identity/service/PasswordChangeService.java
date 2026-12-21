package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordChangeService {

    private final UserRepository users;
    private final PasswordChecker passwordChecker;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicy passwordPolicy;
    private final SessionTerminator sessionTerminator;
    private final Clock clock;

    PasswordChangeService(UserRepository users, PasswordChecker passwordChecker, PasswordEncoder passwordEncoder,
            PasswordPolicy passwordPolicy, SessionTerminator sessionTerminator, Clock clock) {
        this.users = users;
        this.passwordChecker = passwordChecker;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicy = passwordPolicy;
        this.sessionTerminator = sessionTerminator;
        this.clock = clock;
    }

    public void changePassword(UUID userId, PasswordChange change) {
        var user = users.findById(userId).orElseThrow(NotFoundException::new);
        if (!passwordChecker.matches(change.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "wrong-current-password",
                    "A senha atual está incorreta.");
        }
        passwordPolicy.validate(change.newPassword());
        user.changePassword(passwordEncoder.encode(change.newPassword()), clock.instant());
        users.save(user);
        sessionTerminator.terminateAllExcept(userId, change.currentSessionId());
    }

    public record PasswordChange(String currentPassword, String newPassword, String currentSessionId) {
    }
}
