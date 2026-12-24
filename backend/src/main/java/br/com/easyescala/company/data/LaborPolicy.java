package br.com.easyescala.company.data;

import br.com.easyescala.company.LaborRuleParameters;
import br.com.easyescala.company.LaborRuleParameters.Breaks;
import br.com.easyescala.company.LaborRuleParameters.Daily;
import br.com.easyescala.company.LaborRuleParameters.Night;
import br.com.easyescala.company.LaborRuleParameters.Rest;
import br.com.easyescala.company.LaborRuleParameters.Sunday;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Immutable
@Table(name = "labor_policies")
public class LaborPolicy {

    @Id
    private UUID id;
    private LocalDate validFrom;
    private LocalDate validTo;
    private BigDecimal weeklyHoursLimit;
    private String legalSource;
    private int dailyLimitMinutes;
    @Column(name = "twelve_by_thirty_six_daily_limit_minutes")
    private int twelveByThirtySixDailyLimitMinutes;
    private int minInterShiftRestMinutes;
    private int maxConsecutiveWorkDays;
    private int minWeeklyRestDays;
    private int longShiftThresholdMinutes;
    private int longBreakMinMinutes;
    private int longBreakMaxMinutes;
    private int shortShiftThresholdMinutes;
    private int shortBreakMinMinutes;
    private int sundayOffMaxWeeksCommerce;
    private int sundayOffWeeksOther;
    private int nightStartMinute;
    private int nightEndMinute;
    private int nightHourSeconds;
    @Column(name = "twelve_by_thirty_six_holiday_compensated")
    private boolean twelveByThirtySixHolidayCompensated;
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, String> ruleSources;

    protected LaborPolicy() {
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public BigDecimal getWeeklyHoursLimit() {
        return weeklyHoursLimit;
    }

    public String getLegalSource() {
        return legalSource;
    }

    public LaborRuleParameters rules() {
        var daily = new Daily(minutes(dailyLimitMinutes), minutes(twelveByThirtySixDailyLimitMinutes));
        var rest = new Rest(minutes(minInterShiftRestMinutes), maxConsecutiveWorkDays, minWeeklyRestDays);
        var breaks = new Breaks(minutes(longShiftThresholdMinutes), minutes(longBreakMinMinutes),
                minutes(longBreakMaxMinutes), minutes(shortShiftThresholdMinutes), minutes(shortBreakMinMinutes));
        var night = new Night(timeOf(nightStartMinute), timeOf(nightEndMinute), Duration.ofSeconds(nightHourSeconds));
        return new LaborRuleParameters(daily, rest, breaks,
                new Sunday(sundayOffMaxWeeksCommerce, sundayOffWeeksOther), night, twelveByThirtySixHolidayCompensated, ruleSources);
    }

    private static LocalTime timeOf(int minuteOfDay) {
        return LocalTime.MIN.plusMinutes(minuteOfDay);
    }

    private static Duration minutes(int value) {
        return Duration.ofMinutes(value);
    }
}
