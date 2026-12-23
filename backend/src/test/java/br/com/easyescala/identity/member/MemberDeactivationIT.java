package br.com.easyescala.identity.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.service.MemberService;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IdentityFixture.CompanyAdmin;
import br.com.easyescala.support.Json;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class MemberDeactivationIT extends ApiIntegrationTest {

    private static final String INACTIVE = "{\"status\":\"INACTIVE\"}";
    private static final String ACTIVE = "{\"status\":\"ACTIVE\"}";

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private MemberService memberService;

    private CompanyAdmin admin;
    private ApiClient adminClient;

    @BeforeEach
    void setUp() throws Exception {
        admin = identity.companyAdmin();
        adminClient = newClient();
        adminClient.login(admin.email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldListAdminsOfTheCompany() throws Exception {
        var other = addAdmin();

        var page = adminClient.get("/api/v1/members?role=COMPANY_ADMIN&status=ACTIVE");

        assertThat(Json.<List<String>>read(page, "$.content[*].email")).containsExactlyInAnyOrder(admin.email(), other.email());
        assertThat(Json.<Integer>read(page, "$.totalElements")).isEqualTo(2);
    }

    @Test
    void shouldEndSessionAndRevokeInvitationsWhenDeactivated() throws Exception {
        var other = addAdmin();
        var otherClient = newClient();
        otherClient.login(other.email(), IdentityFixture.PASSWORD);
        var invitationId = Json.<String>read(otherClient.post("/api/v1/invitations",
                "{\"name\":\"Ana\",\"email\":\"%s\",\"role\":\"COMPANY_ADMIN\"}"
                        .formatted(IdentityFixture.uniqueEmail())), "$.id");

        var response = adminClient.patch("/api/v1/members/" + membershipId(other.userId()), INACTIVE);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(response, "$.status")).isEqualTo("INACTIVE");
        assertThat(otherClient.get("/api/v1/invitations").getResponse().getStatus()).isEqualTo(401);
        assertThat(invitationStatus(UUID.fromString(invitationId))).isEqualTo("REVOKED");
        var relogin = newClient().login(other.email(), IdentityFixture.PASSWORD);
        assertThat(relogin.getResponse().getStatus()).isEqualTo(401);
        assertThat(Json.<String>read(relogin, "$.type")).endsWith("/access-ended");
    }

    @Test
    void shouldGiveAccessBackWhenReactivated() throws Exception {
        var other = addAdmin();
        var membership = membershipId(other.userId());
        adminClient.patch("/api/v1/members/" + membership, INACTIVE);

        var reactivated = adminClient.patch("/api/v1/members/" + membership, ACTIVE);

        assertThat(Json.<String>read(reactivated, "$.status")).isEqualTo("ACTIVE");
        var client = newClient();
        client.login(other.email(), IdentityFixture.PASSWORD);
        assertThat(client.get("/api/v1/invitations").getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldRefuseToDeactivateSelf() throws Exception {
        addAdmin();

        var response = adminClient.patch("/api/v1/members/" + membershipId(admin.userId()), INACTIVE);

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/cannot-deactivate-self");
    }

    @Test
    void shouldRefuseToDeactivateLastActiveAdmin() {
        var membership = membershipId(admin.userId());

        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> memberService.changeStatus(admin.companyId(), membership,
                MembershipStatus.INACTIVE, UUID.randomUUID())))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.type()).isEqualTo("last-active-admin"));
    }

    private CompanyAdmin addAdmin() {
        var email = IdentityFixture.uniqueEmail();
        var user = identity.member(email);
        identity.grant(admin.companyId(), user.getId(), Role.COMPANY_ADMIN);
        return new CompanyAdmin(admin.companyId(), user.getId(), email);
    }

    private UUID membershipId(UUID userId) {
        return TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT id FROM memberships WHERE user_id = ? AND company_id = ?")
                .params(userId, admin.companyId()).query(UUID.class).single());
    }

    private String invitationStatus(UUID id) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT status FROM invitations WHERE id = ?").param(id)
                .query(String.class).single());
    }
}
