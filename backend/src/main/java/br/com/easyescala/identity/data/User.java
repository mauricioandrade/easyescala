package br.com.easyescala.identity.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    private UUID id;
    private String email;
    private String name;
    @Column(name = "password_hash")
    private String passwordHash;
    @Column(name = "platform_admin")
    private boolean platformAdmin;
    @Enumerated(EnumType.STRING)
    private UserStatus status;
    @Column(name = "failed_login_attempts")
    private int failedLoginAttempts;
    @Column(name = "locked_until")
    private Instant lockedUntil;
    @Column(name = "password_changed_at")
    private Instant passwordChangedAt;
    @Column(name = "created_at")
    private Instant createdAt;
    @Version
    private long version;

    protected User() {
    }

    private User(String email, String name, boolean platformAdmin, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.email = normalizeEmail(email);
        this.name = name.strip();
        this.platformAdmin = platformAdmin;
        this.status = UserStatus.ACTIVE;
        this.createdAt = createdAt;
    }

    public static User platformAdmin(String email, String name, Instant createdAt) {
        return new User(email, name, true, createdAt);
    }

    public static User member(String email, String name, Instant createdAt) {
        return new User(email, name, false, createdAt);
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public void changePassword(String newHash, Instant when) {
        this.passwordHash = newHash;
        this.passwordChangedAt = when;
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    public void registerFailedLogin(Instant now, int maxAttempts, Duration lockDuration) {
        failedLoginAttempts++;
        if (failedLoginAttempts >= maxAttempts) {
            lockedUntil = now.plus(lockDuration);
            failedLoginAttempts = 0;
        }
    }

    public void registerSuccessfulLogin() {
        failedLoginAttempts = 0;
        lockedUntil = null;
    }

    public boolean canLogIn() {
        return status == UserStatus.ACTIVE && passwordHash != null;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isPlatformAdmin() {
        return platformAdmin;
    }

    public UserStatus getStatus() {
        return status;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    public Instant getPasswordChangedAt() {
        return passwordChangedAt;
    }
}
