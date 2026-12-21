package br.com.easyescala.identity.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.identity.InvitationIssued;
import br.com.easyescala.identity.InvitationService;
import br.com.easyescala.identity.NewInvitation;
import br.com.easyescala.shared.events.FailedEventResubmitter;
import br.com.easyescala.shared.security.TokenGenerator;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IntegrationTest;
import br.com.easyescala.support.InvitationTokens;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

class InvitationMailerIT extends IntegrationTest {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private CapturingEmailSender mail;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private ApplicationEventPublisher events;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private FailedEventResubmitter resubmitter;

    @Test
    void shouldEmailLinkAndStoreOnlyTheHashValidForSeventyTwoHours() {
        var email = IdentityFixture.uniqueEmail();
        var invitation = invite(email);

        var token = InvitationTokens.awaitLinkToken(mail, email, 1);

        var message = mail.lastTo(email).orElseThrow();
        assertThat(message.body()).contains("http://localhost:5173/convite/" + token).contains("Posto Teste");
        assertThat(message.subject()).contains("Posto Teste");
        var hash = InvitationTokens.tokenHash(jdbcClient, invitation).orElseThrow();
        assertThat(hash).isEqualTo(TokenGenerator.hash(token)).isNotEqualTo(token);
        var expiresAt = TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT token_expires_at FROM invitations WHERE id = ?").param(invitation)
                .query(OffsetDateTime.class).single()).toInstant();
        assertThat(Duration.between(Instant.now(), expiresAt)).isBetween(Duration.ofHours(71), Duration.ofHours(72));
    }

    @Test
    void shouldReplaceTokenWhenDeliveryIsRetried() {
        var email = IdentityFixture.uniqueEmail();
        var invitation = invite(email);
        var firstToken = InvitationTokens.awaitLinkToken(mail, email, 1);

        transactionTemplate.executeWithoutResult(status -> events.publishEvent(new InvitationIssued(invitation)));

        var secondToken = InvitationTokens.awaitLinkToken(mail, email, 2);
        assertThat(secondToken).isNotEqualTo(firstToken);
        assertThat(InvitationTokens.tokenHash(jdbcClient, invitation)).contains(TokenGenerator.hash(secondToken));
    }

    @Test
    void shouldDeliverInvitationWhenFailedDeliveryIsResubmitted() {
        var email = IdentityFixture.uniqueEmail();
        mail.failNextTo(email);
        var invitation = invite(email);
        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> failedPublications(invitation) == 1);

        resubmitter.resubmitOlderThan(Duration.ZERO);

        var token = InvitationTokens.awaitLinkToken(mail, email, 1);
        assertThat(InvitationTokens.tokenHash(jdbcClient, invitation)).contains(TokenGenerator.hash(token));
        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> failedPublications(invitation) == 0);
    }

    private int failedPublications(UUID invitation) {
        return jdbcClient.sql("""
                        SELECT count(*) FROM event_publication
                        WHERE status = 'FAILED' AND completion_date IS NULL AND serialized_event LIKE ?""")
                .param("%" + invitation + "%").query(Integer.class).single();
    }

    private UUID invite(String email) {
        var admin = identity.companyAdmin();
        return TenantContext.runAsSystem(() -> invitationService.invite(
                new NewInvitation(admin.companyId(), "Joana Souza", email, Role.COMPANY_ADMIN), admin.userId())).id();
    }
}
