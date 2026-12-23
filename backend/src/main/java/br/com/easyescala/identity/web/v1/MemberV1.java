package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.service.MemberView;
import br.com.easyescala.identity.service.MemberView.DepartmentRef;
import br.com.easyescala.shared.tenant.Role;
import java.util.List;
import java.util.UUID;

public record MemberV1(UUID id, UUID userId, String name, String email, Role role, MembershipStatus status,
        List<MemberDepartmentV1> departments) {

    static MemberV1 from(MemberView view) {
        return new MemberV1(view.id(), view.userId(), view.name(), view.email(), view.role(), view.status(),
                view.departments().stream().map(MemberDepartmentV1::from).toList());
    }

    public record MemberDepartmentV1(UUID id, String name) {

        static MemberDepartmentV1 from(DepartmentRef ref) {
            return new MemberDepartmentV1(ref.id(), ref.name());
        }
    }
}
