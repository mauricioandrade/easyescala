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

    @Test
    void shouldAccessAnyDepartmentWhenScopeIsCompanyAdmin() {
        var scope = AccessScope.companyAdmin(USER, UUID.randomUUID());

        var canAccess = scope.canAccessDepartment(UUID.randomUUID());

        assertThat(canAccess).isTrue();
        assertThat(scope.allDepartments()).isTrue();
    }

    @Test
    void shouldAccessOnlyOwnDepartmentsWhenScopeIsManager() {
        var ownDepartment = UUID.randomUUID();
        var scope = AccessScope.manager(USER, UUID.randomUUID(), Set.of(ownDepartment));

        var canAccessOwn = scope.canAccessDepartment(ownDepartment);
        var canAccessOther = scope.canAccessDepartment(UUID.randomUUID());

        assertThat(canAccessOwn).isTrue();
        assertThat(canAccessOther).isFalse();
        assertThat(scope.allDepartments()).isFalse();
    }

    @Test
    void shouldAccessNoDepartmentWhenScopeIsEmployee() {
        var scope = new AccessScope(USER, UUID.randomUUID(), Role.EMPLOYEE, Set.of());

        var canAccess = scope.canAccessDepartment(UUID.randomUUID());

        assertThat(canAccess).isFalse();
    }
}
