package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.PasswordResetToken;
import br.com.easyescala.identity.data.PasswordResetTokenRepository;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.data.UserStatus;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.security.TokenGenerator;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordResetService {

    static final Duration VALIDITY = Duration.ofHours(1);

    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final TokenGenerator tokenGenerator;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptPolicy attemptPolicy;
    private final SessionTerminator sessionTerminator;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    PasswordResetService(UserRepository users, PasswordResetTokenRepository tokens, TokenGenerator tokenGenerator,
            PasswordPolicy passwordPolicy, PasswordEncoder passwordEncoder, LoginAttemptPolicy attemptPolicy,
            SessionTerminator sessionTerminator, ApplicationEventPublisher events, Clock clock) {
        this.users = users;
        this.tokens = tokens;
        this.tokenGenerator = tokenGenerator;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
        this.attemptPolicy = attemptPolicy;
        this.sessionTerminator = sessionTerminator;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public void request(String email) {
        users.findByEmail(User.normalizeEmail(email))
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .ifPresent(user -> events.publishEvent(new PasswordResetRequested(user.getId())));
    }

    @Transactional
    Optional<IssuedReset> issueToken(UUID userId) {
        return users.findById(userId)
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .map(user -> {
                    var now = clock.instant();
                    tokens.invalidateOpenTokens(userId, now);
                    var token = tokenGenerator.generate();
                    tokens.save(new PasswordResetToken(userId, token.hash(), now.plus(VALIDITY), now));
                    return new IssuedReset(user.getEmail(), user.getName(), token.raw());
                });
    }

    @Transactional(readOnly = true)
    public void validate(String rawToken) {
        usableToken(rawToken);
    }

    @Transactional
    public void reset(String rawToken, String newPassword) {
        var token = usableToken(rawToken);
        passwordPolicy.validate(newPassword);
        var now = clock.instant();
        var user = users.findById(token.getUserId()).orElseThrow(NotFoundException::new);
        user.changePassword(passwordEncoder.encode(newPassword), now);
        attemptPolicy.registerSuccess(user);
        token.markUsed(now);
        sessionTerminator.terminateAll(user.getId());
    }

    private PasswordResetToken usableToken(String rawToken) {
        return tokens.findByTokenHash(TokenGenerator.hash(rawToken))
                .filter(token -> token.isUsable(clock.instant()))
                .orElseThrow(NotFoundException::new);
    }

    record IssuedReset(String email, String name, String rawToken) {
    }
}
