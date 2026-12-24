package br.com.easyescala.scheduling.domain;

import java.util.List;

/**
 * A ready-made cycle: each day is work or rest, and the admin picks the shift of each work day. Some cycles are only
 * accepted with a collective agreement.
 */
public record PatternTemplate(String key, boolean twelveByThirtySix, boolean requiresAgreement, List<Boolean> workDays) {

    public PatternTemplate {
        workDays = List.copyOf(workDays);
    }
}
