package br.com.easyescala.workforce.service;

import br.com.easyescala.billing.EmployeeLimitLock;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.workforce.data.EmploymentRepository;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
class EmployeeLimit {

    private static final String MESSAGE = "Seu plano permite %d funcionários; fale com o suporte.";

    private final EmployeeLimitLock lock;
    private final EmploymentRepository employments;

    EmployeeLimit(EmployeeLimitLock lock, EmploymentRepository employments) {
        this.lock = lock;
        this.employments = employments;
    }

    void ensureRoomFor(UUID companyId, EmploymentPeriod candidate, UUID excludedEmployeeId) {
        var limit = lock.lockEmployeeLimit(companyId);
        if (limit.isEmpty()) {
            return;
        }
        var others = employments.findNotDismissedBefore(companyId, candidate.admissionDate()).stream()
                .filter(employment -> !Objects.equals(employment.getEmployeeId(), excludedEmployeeId))
                .map(employment -> new EmploymentPeriod(employment.getAdmissionDate(), employment.getDismissalDate()))
                .toList();
        if (peakDuring(candidate, others) + 1 > limit.getAsInt()) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "employee-limit-reached",
                    MESSAGE.formatted(limit.getAsInt()), Map.of("maxActiveEmployees", limit.getAsInt()));
        }
    }

    static long peakDuring(EmploymentPeriod candidate, List<EmploymentPeriod> others) {
        var laterAdmissions = others.stream().map(EmploymentPeriod::admissionDate).filter(candidate::covers);
        return Stream.concat(Stream.of(candidate.admissionDate()), laterAdmissions)
                .mapToLong(date -> others.stream().filter(period -> period.covers(date)).count())
                .max()
                .orElse(0L);
    }
}
