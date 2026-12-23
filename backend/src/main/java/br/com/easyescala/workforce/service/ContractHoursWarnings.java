package br.com.easyescala.workforce.service;

import br.com.easyescala.company.LaborPolicyProvider;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ContractHoursWarnings {

    static final String CODE = "CONTRACT_ABOVE_WEEKLY_LIMIT";
    private static final String SEVERITY = "LEGAL_WARNING";
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String MESSAGE = "A jornada contratual informada (%s h por semana) passa do limite de %s h "
            + "semanais da lei em vigor em %s. A escala planejada com essa jornada pode gerar horas extras "
            + "habituais e passivo trabalhista. Confira o contrato.";

    private final LaborPolicyProvider policies;

    ContractHoursWarnings(LaborPolicyProvider policies) {
        this.policies = policies;
    }

    public List<EmployeeWarning> evaluate(int weeklyContractMinutes, LocalDate referenceDate) {
        var policy = policies.forDate(referenceDate);
        var contractHours = hours(weeklyContractMinutes);
        if (contractHours.compareTo(policy.weeklyHoursLimit()) <= 0) {
            return List.of();
        }
        var message = MESSAGE.formatted(format(contractHours), format(policy.weeklyHoursLimit()),
                referenceDate.format(DATE));
        return List.of(new EmployeeWarning(CODE, SEVERITY, message, policy.legalSource()));
    }

    static BigDecimal hours(int minutes) {
        return BigDecimal.valueOf(minutes).divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);
    }

    private static String format(BigDecimal hours) {
        return hours.stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
