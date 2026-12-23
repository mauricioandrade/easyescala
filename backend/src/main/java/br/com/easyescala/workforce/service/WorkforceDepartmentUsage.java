package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentUsage;
import br.com.easyescala.workforce.data.DepartmentHeadcountRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class WorkforceDepartmentUsage implements DepartmentUsage {

    private final DepartmentHeadcountRepository headcount;
    private final Clock clock;

    WorkforceDepartmentUsage(DepartmentHeadcountRepository headcount, Clock clock) {
        this.headcount = headcount;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public long countBlockingEmployees(UUID departmentId) {
        return headcount.countNotDismissed(departmentId, LocalDate.now(clock));
    }
}
