package br.com.easyescala.scheduling.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Ready-made patterns. The 6x1 is not offered. In 12x72 the two work days use different shifts
 * (day and night), so that each rest lasts 72 hours.
 */
public final class PatternTemplates {

    private static final Set<String> AGREEMENT_ONLY = Set.of("24x48", "24x72");
    private static final List<PatternTemplate> ALL = List.of(
            of("5x2", false, "WWWWWRR"),
            of("12x36", true, "WR"),
            of("4x2", false, "WWWWRR"),
            of("4x3", false, "WWWWRRR"),
            of("24x48", false, "WRR"),
            of("24x72", false, "WRRR"),
            of("12x60", false, "WRR"),
            of("12x72", false, "WRRWRRR"));

    private PatternTemplates() {
    }

    public static List<PatternTemplate> all() {
        return ALL;
    }

    private static PatternTemplate of(String key, boolean twelveByThirtySix, String days) {
        var workDays = Arrays.stream(days.split("")).map("W"::equals).toList();
        return new PatternTemplate(key, twelveByThirtySix, AGREEMENT_ONLY.contains(key), workDays);
    }
}
