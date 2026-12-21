package br.com.easyescala.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@Import({TestMailConfig.class, TestClockConfig.class, IdentityFixture.class, InvitationFixture.class})
@ActiveProfiles("test")
public abstract class IntegrationTest {

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        var container = PostgresTestContainer.instance();
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", () -> PostgresTestContainer.APP_USER);
        registry.add("spring.datasource.password", () -> PostgresTestContainer.APP_PASSWORD);
        registry.add("spring.flyway.user", () -> PostgresTestContainer.OWNER_USER);
        registry.add("spring.flyway.password", () -> PostgresTestContainer.OWNER_PASSWORD);
        registry.add("spring.flyway.placeholders.app-role", () -> PostgresTestContainer.APP_USER);
    }
}
