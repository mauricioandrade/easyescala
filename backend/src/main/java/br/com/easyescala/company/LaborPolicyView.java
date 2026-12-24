package br.com.easyescala.company;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LaborPolicyView(LocalDate validFrom, LocalDate validTo, BigDecimal weeklyHoursLimit,
        String legalSource, LaborRuleParameters rules) {
}
