package br.com.easyescala.shared.tenant;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DelegatingDataSource;

public class TenantAwareDataSource extends DelegatingDataSource {

    private static final String APPLY_TENANT =
            "SELECT set_config('app.company_id', ?, false), set_config('app.bypass_rls', ?, false)";
    private static final String BYPASS_ON = "on";
    private static final String BYPASS_OFF = "off";
    private static final String NO_COMPANY = "";

    public TenantAwareDataSource(DataSource target) {
        super(target);
    }

    @Override
    public Connection getConnection() throws SQLException {
        return applyTenant(obtainTargetDataSource().getConnection());
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return applyTenant(obtainTargetDataSource().getConnection(username, password));
    }

    private Connection applyTenant(Connection connection) throws SQLException {
        try (var statement = connection.prepareStatement(APPLY_TENANT)) {
            statement.setString(1, TenantContext.companyId().map(UUID::toString).orElse(NO_COMPANY));
            statement.setString(2, TenantContext.isRlsBypassed() ? BYPASS_ON : BYPASS_OFF);
            statement.execute();
            return connection;
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }
}
