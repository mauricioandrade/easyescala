package br.com.easyescala.support;

import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.test.web.servlet.MvcResult;

public final class ManagerInvitations {

    public static final String ACCEPT_WITH_PASSWORD = """
            {"password":"%s","acceptTerms":true,"termsVersion":"2026-12","privacyVersion":"2026-12"}
            """.formatted(IdentityFixture.PASSWORD);

    private ManagerInvitations() {
    }

    public static MvcResult invite(ApiClient admin, String email, Collection<UUID> departmentIds) throws Exception {
        var ids = departmentIds.stream().map(id -> "\"" + id + "\"").collect(Collectors.joining(","));
        return admin.post("/api/v1/invitations",
                "{\"name\":\"Gestora\",\"email\":\"%s\",\"role\":\"MANAGER\",\"departmentIds\":[%s]}"
                        .formatted(email, ids));
    }

    public static ApiClient acceptAsNewAccount(ApiClient client, CapturingEmailSender mail, String email)
            throws Exception {
        var token = InvitationTokens.awaitLinkToken(mail, email, 1);
        client.post("/api/v1/public/invitations/" + token + "/accept", ACCEPT_WITH_PASSWORD);
        return client;
    }
}
