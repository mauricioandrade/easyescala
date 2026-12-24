package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.KnownWarningRecord;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface KnownWarningRepositoryPort {

    /**
     * The warnings of the company that were not revoked, the most recent first.
     */
    List<KnownWarningRecord> findActive(UUID companyId);

    void add(UUID companyId, KnownWarningRecord warning);

    void revoke(UUID companyId, UUID id, Revocation revocation);

    record Revocation(Instant at, UUID by) {
    }
}
