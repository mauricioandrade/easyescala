package br.com.easyescala.shared.tenant;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record AccessScope(UUID userId, UUID companyId, Role role, Set<UUID> departmentIds) {

    public AccessScope {
        Objects.requireNonNull(userId, "userId is required");
        Objects.requireNonNull(role, "role is required");
        if (role != Role.PLATFORM_ADMIN && companyId == null) {
            throw new IllegalArgumentException("companyId is required for role " + role);
        }
        departmentIds = departmentIds == null ? Set.of() : Set.copyOf(departmentIds);
    }

    public static AccessScope platformAdmin(UUID userId) {
        return new AccessScope(userId, null, Role.PLATFORM_ADMIN, Set.of());
    }

    public static AccessScope companyAdmin(UUID userId, UUID companyId) {
        return new AccessScope(userId, companyId, Role.COMPANY_ADMIN, Set.of());
    }

    public static AccessScope manager(UUID userId, UUID companyId, Set<UUID> departmentIds) {
        return new AccessScope(userId, companyId, Role.MANAGER, departmentIds);
    }

    public boolean isPlatformAdmin() {
        return role == Role.PLATFORM_ADMIN;
    }

    public boolean allDepartments() {
        return role == Role.COMPANY_ADMIN;
    }

    public boolean canAccessDepartment(UUID departmentId) {
        return allDepartments() || departmentIds.contains(departmentId);
    }

    public UUID requireCompanyId() {
        if (companyId == null) {
            throw new IllegalStateException("No active company in the access scope");
        }
        return companyId;
    }
}
