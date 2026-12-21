package br.com.easyescala.identity;

import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.data.UserStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyAdminDirectory {

    private final MembershipRepository memberships;
    private final UserRepository users;

    CompanyAdminDirectory(MembershipRepository memberships, UserRepository users) {
        this.memberships = memberships;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<AdminContact> activeAdmins(UUID companyId) {
        var userIds = memberships.findActiveAdminUserIds(companyId);
        return users.findAllById(userIds).stream()
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .map(user -> new AdminContact(user.getId(), user.getName(), user.getEmail()))
                .toList();
    }
}
