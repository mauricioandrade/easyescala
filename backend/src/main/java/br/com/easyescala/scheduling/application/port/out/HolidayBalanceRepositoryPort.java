package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.holiday.HolidayOpening;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface HolidayBalanceRepositoryPort {

    /**
     * The most recent opening of each employee that has one.
     */
    Map<UUID, OpeningRecord> findOpenings(UUID companyId, Collection<UUID> employeeIds);

    /**
     * Stores a new opening, which replaces the previous one, recording the user of the scope as its author.
     */
    void add(AccessScope scope, UUID employeeId, OpeningRecord opening);

    record OpeningRecord(HolidayOpening opening, String note) {
    }
}
