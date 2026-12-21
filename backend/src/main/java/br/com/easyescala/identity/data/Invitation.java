package br.com.easyescala.identity.data;

import br.com.easyescala.shared.tenant.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invitations")
public class Invitation {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    private String email;
    private String name;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private InvitationStatus status;
    @Column(name = "token_hash")
    private String tokenHash;
    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;
    @Column(name = "invited_by")
    private UUID invitedBy;
    @Column(name = "accepted_user_id")
    private UUID acceptedUserId;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    protected Invitation() {
    }

    public Invitation(Invitee invitee, UUID invitedBy, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.companyId = invitee.companyId();
        this.email = User.normalizeEmail(invitee.email());
        this.name = invitee.name().strip();
        this.role = invitee.role();
        this.status = InvitationStatus.PENDING;
        this.invitedBy = invitedBy;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public boolean isExpired(Instant now) {
        return status == InvitationStatus.PENDING && tokenExpiresAt != null && !now.isBefore(tokenExpiresAt);
    }

    public InvitationStatus effectiveStatus(Instant now) {
        return isExpired(now) ? InvitationStatus.EXPIRED : status;
    }

    public void issueToken(String hash, Instant expiresAt, Instant now) {
        this.tokenHash = hash;
        this.tokenExpiresAt = expiresAt;
        this.updatedAt = now;
    }

    public void invalidateToken(Instant now) {
        issueToken(null, null, now);
    }

    public void revoke(Instant now) {
        this.status = InvitationStatus.REVOKED;
        invalidateToken(now);
    }

    public void expire(Instant now) {
        this.status = InvitationStatus.EXPIRED;
        invalidateToken(now);
    }

    public void accept(UUID userId, Instant now) {
        this.status = InvitationStatus.ACCEPTED;
        this.acceptedUserId = userId;
        invalidateToken(now);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getTokenExpiresAt() {
        return tokenExpiresAt;
    }

    public UUID getInvitedBy() {
        return invitedBy;
    }

    public UUID getAcceptedUserId() {
        return acceptedUserId;
    }

    public record Invitee(UUID companyId, String email, String name, Role role) {
    }
}
