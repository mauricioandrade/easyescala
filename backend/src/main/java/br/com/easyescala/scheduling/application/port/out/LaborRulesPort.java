package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.EffectiveRules;
import java.time.LocalDate;
import java.util.Map;

public interface LaborRulesPort {

    EffectiveRules rulesOn(LocalDate date);

    /**
     * The rules in force on each date from the first to the last one, inclusive.
     */
    Map<LocalDate, EffectiveRules> rulesBetween(LocalDate from, LocalDate to);
}
