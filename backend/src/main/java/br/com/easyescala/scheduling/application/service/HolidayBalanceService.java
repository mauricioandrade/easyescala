package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.HolidayBalanceUseCase;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.HolidayBalanceRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.HolidayBalanceRepositoryPort.OpeningRecord;
import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class HolidayBalanceService implements HolidayBalanceUseCase {

    private final HolidayBalances balances;
    private final HolidayBalanceRepositoryPort repository;
    private final RosterPort roster;
    private final AuditPort audit;
    private final Clock clock;

    HolidayBalanceService(HolidayBalances balances, HolidayBalanceRepositoryPort repository, RosterPort roster,
            AuditPort audit, Clock clock) {
        this.balances = balances;
        this.repository = repository;
        this.roster = roster;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeBalance find(AccessScope scope, UUID employeeId) {
        if (!roster.isReadable(scope, employeeId)) {
            throw new NotFoundException();
        }
        return balanceOf(scope.requireCompanyId(), employeeId);
    }

    @Override
    public EmployeeBalance setOpening(AccessScope scope, UUID employeeId, NewOpening request) {
        if (!scope.allDepartments() || !roster.isReadable(scope, employeeId)) {
            throw new NotFoundException();
        }
        var companyId = scope.requireCompanyId();
        repository.add(scope, employeeId, new OpeningRecord(request.opening(), request.note()));
        audit.record("holiday-balance.opening-set", companyId, employeeId);
        return balanceOf(companyId, employeeId);
    }

    private EmployeeBalance balanceOf(UUID companyId, UUID employeeId) {
        var ids = List.of(employeeId);
        var balance = balances.of(companyId, ids).get(employeeId);
        var opening = repository.findOpenings(companyId, ids).get(employeeId);
        return new EmployeeBalance(balance, balance.workedIn(LocalDate.now(clock).getYear()),
                opening == null ? null : opening.note());
    }
}
