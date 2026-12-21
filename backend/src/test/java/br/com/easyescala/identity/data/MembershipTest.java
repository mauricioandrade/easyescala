package br.com.easyescala.identity.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.tenant.Role;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MembershipTest {

    @Test
    void shouldRejectPlatformAdminAsMembershipRole() {
        assertThatThrownBy(() -> new Membership(UUID.randomUUID(), UUID.randomUUID(), Role.PLATFORM_ADMIN, Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldStartActiveWhenCreated() {
        var membership = new Membership(UUID.randomUUID(), UUID.randomUUID(), Role.COMPANY_ADMIN, Instant.now());

        assertThat(membership.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
    }

    @Test
    void shouldNormalizeEmailWhenCreatingUser() {
        var user = User.member("  Maria@Posto.COM ", " Maria ", Instant.now());

        assertThat(user.getEmail()).isEqualTo("maria@posto.com");
        assertThat(user.getName()).isEqualTo("Maria");
        assertThat(user.isPlatformAdmin()).isFalse();
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}
