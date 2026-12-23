package br.com.easyescala.support;

import br.com.easyescala.company.CompanyService;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class IdentityFixture {

    public static final String PASSWORD = "girassol-na-janela-42";

    private final UserRepository users;
    private final MembershipRepository memberships;
    private final PasswordEncoder passwordEncoder;
    private final CompanyService companyService;

    IdentityFixture(UserRepository users, MembershipRepository memberships, PasswordEncoder passwordEncoder,
            CompanyService companyService) {
        this.users = users;
        this.memberships = memberships;
        this.passwordEncoder = passwordEncoder;
        this.companyService = companyService;
    }

    public CompanyAdmin companyAdmin() {
        var company = CompanyFixture.create(companyService);
        var email = uniqueEmail();
        var user = member(email);
        grant(company.id(), user.getId(), Role.COMPANY_ADMIN);
        return new CompanyAdmin(company.id(), user.getId(), email);
    }

    public record CompanyAdmin(UUID companyId, UUID userId, String email) {
    }

    public static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@easyescala.test";
    }

    public User member(String email) {
        return save(User.member(email, "Maria Teste", Instant.now()));
    }

    public User activeMember(String email) {
        var user = member(email);
        grant(CompanyFixture.create(companyService).id(), user.getId(), Role.EMPLOYEE);
        return user;
    }

    public User platformAdmin(String email) {
        return save(User.platformAdmin(email, "Admin Plataforma", Instant.now()));
    }

    public void grant(UUID companyId, UUID userId, Role role) {
        TenantContext.runAsSystem(() -> memberships.save(new Membership(companyId, userId, role, Instant.now())));
    }

    private User save(User user) {
        user.changePassword(passwordEncoder.encode(PASSWORD), Instant.now());
        return users.save(user);
    }
}
