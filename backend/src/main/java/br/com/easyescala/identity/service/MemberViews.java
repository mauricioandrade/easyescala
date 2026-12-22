package br.com.easyescala.identity.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.identity.data.ManagerScope;
import br.com.easyescala.identity.data.ManagerScopeRepository;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.service.MemberView.DepartmentRef;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

@Component
class MemberViews {

    private final UserRepository users;
    private final ManagerScopeRepository managerScopes;
    private final DepartmentDirectory departments;

    MemberViews(UserRepository users, ManagerScopeRepository managerScopes, DepartmentDirectory departments) {
        this.users = users;
        this.managerScopes = managerScopes;
        this.departments = departments;
    }

    Page<MemberView> toViews(UUID companyId, Page<Membership> page) {
        var memberships = page.getContent();
        var usersById = users.findAllById(memberships.stream().map(Membership::getUserId).toList()).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        var scopes = managerScopes.findByMembershipIdIn(memberships.stream().map(Membership::getId).toList());
        var names = departments.listActiveIn(companyId, scopes.stream().map(ManagerScope::getDepartmentId).toList())
                .stream().collect(Collectors.toMap(DepartmentView::id, DepartmentView::name));
        return page.map(membership -> view(membership, usersById.get(membership.getUserId()),
                refs(membership, scopes, names)));
    }

    MemberView toView(Membership membership) {
        return toViews(membership.getCompanyId(), new PageImpl<>(List.of(membership))).getContent().getFirst();
    }

    private static List<DepartmentRef> refs(Membership membership, List<ManagerScope> scopes, Map<UUID, String> names) {
        return scopes.stream()
                .filter(scope -> scope.getMembershipId().equals(membership.getId()))
                .filter(scope -> names.containsKey(scope.getDepartmentId()))
                .map(scope -> new DepartmentRef(scope.getDepartmentId(), names.get(scope.getDepartmentId())))
                .sorted((first, second) -> first.name().compareToIgnoreCase(second.name()))
                .toList();
    }

    private static MemberView view(Membership membership, User user, List<DepartmentRef> departments) {
        return new MemberView(membership.getId(), membership.getUserId(), user.getName(), user.getEmail(),
                membership.getRole(), membership.getStatus(), departments);
    }
}
