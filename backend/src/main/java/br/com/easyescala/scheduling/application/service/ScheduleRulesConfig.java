package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.domain.rule.BreakCoverageRule;
import br.com.easyescala.scheduling.domain.rule.ConsecutiveWorkDaysRule;
import br.com.easyescala.scheduling.domain.rule.CoverageRule;
import br.com.easyescala.scheduling.domain.rule.DailyHoursRule;
import br.com.easyescala.scheduling.domain.rule.HolidayCompensationRule;
import br.com.easyescala.scheduling.domain.rule.InterShiftRestRule;
import br.com.easyescala.scheduling.domain.rule.IntraShiftBreakRule;
import br.com.easyescala.scheduling.domain.rule.MonthlyAverageRule;
import br.com.easyescala.scheduling.domain.rule.OutsideEmploymentRule;
import br.com.easyescala.scheduling.domain.rule.OverlapRule;
import br.com.easyescala.scheduling.domain.rule.RuleEngine;
import br.com.easyescala.scheduling.domain.rule.SundayOffRule;
import br.com.easyescala.scheduling.domain.rule.WeeklyHoursRule;
import br.com.easyescala.scheduling.domain.rule.WeeklyRestRule;
import br.com.easyescala.scheduling.domain.rule.WorkOnAbsenceRule;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ScheduleRulesConfig {

    @Bean
    RuleEngine ruleEngine() {
        return new RuleEngine(List.of(
                new OverlapRule(),
                new OutsideEmploymentRule(),
                new WorkOnAbsenceRule(),
                new InterShiftRestRule(),
                new ConsecutiveWorkDaysRule(),
                new DailyHoursRule(),
                new WeeklyRestRule(),
                new WeeklyHoursRule(),
                new MonthlyAverageRule(),
                new IntraShiftBreakRule(),
                new SundayOffRule(),
                new HolidayCompensationRule(),
                new CoverageRule(),
                new BreakCoverageRule()));
    }
}
