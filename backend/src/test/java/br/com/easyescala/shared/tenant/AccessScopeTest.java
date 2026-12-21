package br.com.easyescala.shared.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AccessScopeTest {

    private static final UUID USER = UUID.randomUUID();

    @Test
    void shouldRejectTenantRoleWhenCompanyIsMissing() {
        assertThatThrownBy(() -> new AccessScope(USER, null, Role.COMPANY_ADMIN, Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldFailWhenRequiringCompanyOfPlatformAdmin() {
        var scope = AccessScope.platformAdmin(USER);

        assertThatThrownBy(scope::requireCompanyId).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldReturnCompanyWhenScopeBelongsToCompany() {
        var company = UUID.randomUUID();
        var scope = new AccessScope(USER, company, Role.MANAGER, null);

        var companyId = scope.requireCompanyId();

        assertThat(companyId).isEqualTo(company);
        assertThat(scope.departmentIds()).isEmpty();
        assertThat(scope.isPlatformAdmin()).isFalse();
    }
}
