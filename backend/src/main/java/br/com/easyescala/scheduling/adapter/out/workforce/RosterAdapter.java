package br.com.easyescala.scheduling.adapter.out.workforce;

import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.EmployeeRoster;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class RosterAdapter implements RosterPort {

    private final EmployeeRoster roster;

    RosterAdapter(EmployeeRoster roster) {
        this.roster = roster;
    }

    @Override
    public boolean isReadable(AccessScope scope, UUID employeeId) {
        return roster.findReadable(scope, employeeId).isPresent();
    }

    @Override
    public boolean isWritable(AccessScope scope, UUID employeeId) {
        return roster.findWritable(scope, employeeId).isPresent();
    }
}
