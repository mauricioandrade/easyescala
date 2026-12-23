package br.com.easyescala.scheduling.domain;

import java.util.List;

/**
 * A ready-made cycle: each day is work or rest, and the admin picks the shift of each work day.
 */
public record PatternTemplate(String key, boolean twelveByThirtySix, List<Boolean> workDays) {

    public PatternTemplate {
        workDays = List.copyOf(workDays);
    }
}
