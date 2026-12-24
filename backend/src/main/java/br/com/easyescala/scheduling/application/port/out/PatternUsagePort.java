package br.com.easyescala.scheduling.application.port.out;

import java.util.UUID;

public interface PatternUsagePort {

    /**
     * Whether any employee has, or had, the pattern assigned.
     */
    boolean isInUse(UUID companyId, UUID patternId);
}
