package br.com.easyescala.shared.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.IntegrationTest;
import java.sql.SQLException;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TenantAwareDataSourceIT extends IntegrationTest {

    private static final String READ_SETTINGS =
            "SELECT current_setting('app.company_id', true), current_setting('app.bypass_rls', true)";

    @Autowired
    private DataSource dataSource;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldWrapApplicationDataSourceWhenContextStarts() {
        assertThat(dataSource).isInstanceOf(TenantAwareDataSource.class);
    }

    @Test
    void shouldSendCompanyToDatabaseWhenScopeIsSet() throws SQLException {
        var company = UUID.randomUUID();
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), company));

        var settings = readSettings();

        assertThat(settings).containsExactly(company.toString(), "off");
    }

    @Test
    void shouldSendEmptyCompanyAndNoBypassWhenThereIsNoContext() throws SQLException {
        var settings = readSettings();

        assertThat(settings).containsExactly("", "off");
    }

    @Test
    void shouldTurnBypassOnWhenRunningAsSystem() {
        var settings = TenantContext.runAsSystem(this::readSettingsUnchecked);

        assertThat(settings[1]).isEqualTo("on");
    }

    private String[] readSettingsUnchecked() {
        try {
            return readSettings();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private String[] readSettings() throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery(READ_SETTINGS)) {
            result.next();
            return new String[] {result.getString(1), result.getString(2)};
        }
    }
}
