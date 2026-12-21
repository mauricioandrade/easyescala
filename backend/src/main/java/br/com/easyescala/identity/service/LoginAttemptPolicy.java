package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.User;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class LoginAttemptPolicy {

    static final int MAX_FAILED_ATTEMPTS = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    public boolean isLocked(User user, Instant now) {
        return user.isLocked(now);
    }

    public void registerFailure(User user, Instant now) {
        user.registerFailedLogin(now, MAX_FAILED_ATTEMPTS, LOCK_DURATION);
    }

    public void registerSuccess(User user) {
        user.registerSuccessfulLogin();
    }
}
