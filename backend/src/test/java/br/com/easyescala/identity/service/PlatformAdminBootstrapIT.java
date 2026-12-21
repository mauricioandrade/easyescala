package br.com.easyescala.identity.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

class PlatformAdminBootstrapIT extends IntegrationTest {

    private static final String STRONG_PASSWORD = "girassol-na-janela-42";

    @Autowired
    private PlatformAdminCreator creator;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void removeExistingPlatformAdmins() {
        var admins = "SELECT id FROM users WHERE platform_admin";
        jdbcClient.sql("DELETE FROM password_reset_tokens WHERE user_id IN (" + admins + ")").update();
        jdbcClient.sql("DELETE FROM terms_acceptances WHERE user_id IN (" + admins + ")").update();
        jdbcClient.sql("DELETE FROM users WHERE platform_admin").update();
    }

    @Test
    void shouldCreatePlatformAdminWithHashedPasswordOnFirstStartup() {
        var email = uniqueEmail();

        bootstrap(email, STRONG_PASSWORD).run(null);

        var admin = users.findByEmail(email.toLowerCase()).orElseThrow();
        assertThat(admin.isPlatformAdmin()).isTrue();
        assertThat(admin.getPasswordHash()).startsWith("{bcrypt}").doesNotContain(STRONG_PASSWORD);
        assertThat(passwordEncoder.matches(STRONG_PASSWORD, admin.getPasswordHash())).isTrue();
        assertThat(admin.getPasswordChangedAt()).isNotNull();
    }

    @Test
    void shouldNotCreateAnotherAdminOnSecondStartup() {
        bootstrap(uniqueEmail(), STRONG_PASSWORD).run(null);

        bootstrap(uniqueEmail(), STRONG_PASSWORD).run(null);

        assertThat(countPlatformAdmins()).isEqualTo(1);
    }

    @Test
    void shouldDoNothingWhenVariablesAreMissing() {
        bootstrap("", "").run(null);
        bootstrap(null, null).run(null);

        assertThat(countPlatformAdmins()).isZero();
    }

    @Test
    void shouldFailStartupWithClearMessageWhenPasswordIsWeak() {
        var bootstrap = bootstrap(uniqueEmail(), "password123");

        assertThatThrownBy(() -> bootstrap.run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("EASYESCALA_BOOTSTRAP_ADMIN_PASSWORD")
                .hasMessageContaining("muito comum");
        assertThat(countPlatformAdmins()).isZero();
    }

    private PlatformAdminBootstrap bootstrap(String email, String password) {
        return new PlatformAdminBootstrap(creator, new BootstrapAdminProperties(email, password, "Admin da Plataforma"));
    }

    private long countPlatformAdmins() {
        return jdbcClient.sql("SELECT count(*) FROM users WHERE platform_admin").query(Long.class).single();
    }

    private static String uniqueEmail() {
        return "Admin-" + UUID.randomUUID() + "@EasyEscala.test";
    }
}
