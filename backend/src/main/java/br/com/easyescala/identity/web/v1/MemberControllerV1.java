package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.service.ManagerScopeService;
import br.com.easyescala.identity.service.MemberService;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.PageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
class MemberControllerV1 {

    private final MemberService memberService;
    private final ManagerScopeService managerScopeService;

    MemberControllerV1(MemberService memberService, ManagerScopeService managerScopeService) {
        this.memberService = memberService;
        this.managerScopeService = managerScopeService;
    }

    @GetMapping
    PageResponse<MemberV1> list(@RequestParam(required = false) Role role,
            @RequestParam(required = false) MembershipStatus status,
            @PageableDefault(sort = "createdAt") Pageable pageable) {
        var page = memberService.list(scope().requireCompanyId(), role, status, pageable);
        return PageResponse.from(page, MemberV1::from);
    }

    @PatchMapping("/{id}")
    MemberV1 update(@PathVariable UUID id, @Valid @RequestBody UpdateMemberRequestV1 body) {
        var scope = scope();
        return MemberV1.from(memberService.changeStatus(scope.requireCompanyId(), id, body.status(), scope.userId()));
    }

    @PutMapping("/{id}/departments")
    MemberV1 changeDepartments(@PathVariable UUID id, @Valid @RequestBody UpdateMemberDepartmentsRequestV1 body) {
        var scope = scope();
        return MemberV1.from(managerScopeService.changeDepartments(scope.requireCompanyId(), id, body.departmentIds(),
                scope.userId()));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
