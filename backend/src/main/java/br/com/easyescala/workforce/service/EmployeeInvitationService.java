package br.com.easyescala.workforce.service;

import br.com.easyescala.identity.EmployeeInvitations;
import br.com.easyescala.identity.EmployeeInvitations.EmployeeInvitee;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeInvitationService {

    private final EmployeeTimelines timelines;
    private final EmployeeInvitations invitations;
    private final EmployeeCommands commands;

    EmployeeInvitationService(EmployeeTimelines timelines, EmployeeInvitations invitations,
            EmployeeCommands commands) {
        this.timelines = timelines;
        this.invitations = invitations;
        this.commands = commands;
    }

    @Transactional
    public EmployeeDetails invite(AccessScope scope, UUID employeeId) {
        send(scope, timelines.requireWritable(scope, employeeId));
        return commands.detail(scope, employeeId);
    }

    @Transactional
    public void revoke(AccessScope scope, UUID employeeId) {
        timelines.requireWritable(scope, employeeId);
        invitations.revoke(scope.requireCompanyId(), employeeId);
    }

    void send(AccessScope scope, ScopedEmployee scoped) {
        var employee = scoped.employee();
        if (scoped.timeline().status() == EmployeeStatus.DISMISSED) {
            throw InvitationErrors.dismissed();
        }
        if (employee.data().email() == null) {
            throw InvitationErrors.withoutEmail();
        }
        if (employee.getUserId() != null) {
            throw InvitationErrors.alreadyLinked();
        }
        invitations.invite(new EmployeeInvitee(employee.getCompanyId(), employee.getId(), employee.data().name(),
                employee.data().email()), scope.userId());
    }

    void emailChanged(UUID companyId, UUID employeeId) {
        invitations.revokePending(companyId, employeeId);
    }
}
