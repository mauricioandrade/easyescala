package br.com.easyescala.identity.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "terms_acceptances")
public class TermsAcceptance {

    @Id
    private UUID id;
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "terms_version")
    private String termsVersion;
    @Column(name = "privacy_version")
    private String privacyVersion;
    @Column(name = "accepted_at")
    private Instant acceptedAt;

    protected TermsAcceptance() {
    }

    public TermsAcceptance(UUID userId, String termsVersion, String privacyVersion, Instant acceptedAt) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.termsVersion = termsVersion;
        this.privacyVersion = privacyVersion;
        this.acceptedAt = acceptedAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTermsVersion() {
        return termsVersion;
    }

    public String getPrivacyVersion() {
        return privacyVersion;
    }
}
