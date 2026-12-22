package br.com.easyescala.support;

import br.com.easyescala.shared.tenant.Role;
import java.time.LocalDate;
import java.util.UUID;

public final class LinkedEmployees {

    private final IdentityFixture identity;
    private final WorkforceSql workforce;
    private final ApiClient admin;
    private final UUID companyId;

    public LinkedEmployees(IdentityFixture identity, WorkforceSql workforce, ApiClient admin, UUID companyId) {
        this.identity = identity;
        this.workforce = workforce;
        this.admin = admin;
        this.companyId = companyId;
    }

    public LinkedEmployee create(Role role, UUID departmentId) throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var user = identity.member(email);
        identity.grant(companyId, user.getId(), role);
        var employeeId = EmployeeApi.createId(admin,
                EmployeeApi.NewEmployeeJson.valid(departmentId).withAdmission(LocalDate.now().minusYears(1)));
        workforce.linkUser(employeeId, user.getId());
        return new LinkedEmployee(employeeId, user.getId(), email);
    }

    public String membershipStatus(LinkedEmployee linked) {
        return workforce.membershipStatus(companyId, linked.userId());
    }

    public record LinkedEmployee(UUID employeeId, UUID userId, String email) {
    }
}
