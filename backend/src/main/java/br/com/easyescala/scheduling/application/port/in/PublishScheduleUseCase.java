package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.shared.tenant.AccessScope;
import java.util.Set;

/**
 * Publishes a draft. From then on it is read-only.
 */
public interface PublishScheduleUseCase {

    /**
     * @throws ScheduleRefusedException if a legal warning is neither known nor acknowledged, or a day is impossible
     */
    ScheduleView publish(AccessScope scope, PublishRequest request);

    /**
     * Acknowledged are the keys of the violations the user saw and accepted.
     */
    record PublishRequest(ScheduleRef schedule, long expectedVersion, Set<String> acknowledged) {
    }
}
