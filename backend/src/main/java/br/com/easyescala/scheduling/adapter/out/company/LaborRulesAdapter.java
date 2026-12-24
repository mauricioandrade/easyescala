package br.com.easyescala.scheduling.adapter.out.company;

import br.com.easyescala.company.LaborPolicyProvider;
import br.com.easyescala.company.LaborPolicyView;
import br.com.easyescala.company.LaborRuleParameters;
import br.com.easyescala.scheduling.application.port.out.LaborRulesPort;
import br.com.easyescala.scheduling.domain.EffectiveRules;
import br.com.easyescala.scheduling.domain.EffectiveRules.Breaks;
import br.com.easyescala.scheduling.domain.EffectiveRules.Daily;
import br.com.easyescala.scheduling.domain.EffectiveRules.Night;
import br.com.easyescala.scheduling.domain.EffectiveRules.Rest;
import br.com.easyescala.scheduling.domain.EffectiveRules.SundayOff;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
class LaborRulesAdapter implements LaborRulesPort {

    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(Duration.ofHours(1).toMinutes());

    private final LaborPolicyProvider policies;

    LaborRulesAdapter(LaborPolicyProvider policies) {
        this.policies = policies;
    }

    @Override
    public EffectiveRules rulesOn(LocalDate date) {
        return toRules(policies.forDate(date));
    }

    @Override
    public Map<LocalDate, EffectiveRules> rulesBetween(LocalDate from, LocalDate to) {
        var byDate = new HashMap<LocalDate, EffectiveRules>();
        var date = from;
        while (!date.isAfter(to)) {
            var policy = policies.forDate(date);
            var last = policy.validTo() == null || policy.validTo().isAfter(to) ? to : policy.validTo();
            var rules = toRules(policy);
            date.datesUntil(last.plusDays(1)).forEach(day -> byDate.put(day, rules));
            date = last.plusDays(1);
        }
        return byDate;
    }

    private static EffectiveRules toRules(LaborPolicyView policy) {
        var weeklyLimit = Duration.ofMinutes(policy.weeklyHoursLimit().multiply(MINUTES_PER_HOUR).longValueExact());
        var parameters = policy.rules();
        var rest = parameters.rest();
        var sunday = parameters.sunday();
        var night = parameters.night();
        return new EffectiveRules(weeklyLimit,
                new Daily(parameters.daily().limit(), parameters.daily().twelveByThirtySixLimit()),
                new Rest(rest.minInterShiftRest(), rest.maxConsecutiveWorkDays(), rest.minWeeklyRestDays()),
                toBreaks(parameters.breaks()), new SundayOff(sunday.maxWeeksCommerce(), sunday.weeksOther()),
                new Night(night.start(), night.end(), night.reducedHour()),
                parameters.twelveByThirtySixHolidayCompensated(), parameters.ruleSources());
    }

    private static Breaks toBreaks(LaborRuleParameters.Breaks breaks) {
        return new Breaks(breaks.longShiftThreshold(), breaks.longBreakMin(), breaks.longBreakMax(),
                breaks.shortShiftThreshold(), breaks.shortBreakMin());
    }
}
