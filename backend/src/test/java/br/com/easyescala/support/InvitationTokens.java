package br.com.easyescala.support;

import br.com.easyescala.shared.tenant.TenantContext;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import org.awaitility.Awaitility;
import org.springframework.jdbc.core.simple.JdbcClient;

public final class InvitationTokens {

    private static final Pattern INVITE_LINK = Pattern.compile("/convite/([A-Za-z0-9_-]+)");

    private InvitationTokens() {
    }

    public static Optional<String> tokenHash(JdbcClient jdbcClient, UUID invitationId) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT token_hash FROM invitations WHERE id = ?")
                .param(invitationId).query(String.class).optional());
    }

    public static String awaitHashChange(JdbcClient jdbcClient, UUID invitationId, String previousHash) {
        return Awaitility.await().atMost(Duration.ofSeconds(10))
                .until(() -> tokenHash(jdbcClient, invitationId).orElse(null),
                        hash -> hash != null && !hash.equals(previousHash));
    }

    public static String awaitLinkToken(CapturingEmailSender mail, String email, int expectedMessages) {
        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> mail.sentTo(email).size() >= expectedMessages);
        var matcher = INVITE_LINK.matcher(mail.lastTo(email).orElseThrow().body());
        if (!matcher.find()) {
            throw new IllegalStateException("No invitation link in e-mail");
        }
        return matcher.group(1);
    }
}
