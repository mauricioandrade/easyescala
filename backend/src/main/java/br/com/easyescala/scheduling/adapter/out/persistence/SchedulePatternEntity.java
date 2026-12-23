package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.domain.PatternDefinition;
import br.com.easyescala.scheduling.domain.PatternPosition;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "schedule_patterns")
class SchedulePatternEntity {

    @Id
    private UUID id;
    private UUID companyId;
    private String name;
    private boolean twelveByThirtySix;
    private Instant archivedAt;
    private Instant createdAt;
    @Version
    private long version;

    protected SchedulePatternEntity() {
    }

    SchedulePatternEntity(UUID companyId, SchedulePattern pattern, Instant createdAt) {
        this.id = pattern.id();
        this.companyId = companyId;
        this.createdAt = createdAt;
        apply(pattern);
    }

    void apply(SchedulePattern pattern) {
        name = pattern.definition().name();
        twelveByThirtySix = pattern.definition().twelveByThirtySix();
        archivedAt = pattern.archivedAt();
    }

    UUID getId() {
        return id;
    }

    UUID getCompanyId() {
        return companyId;
    }

    SchedulePattern toDomain(List<PatternPosition> positions) {
        return new SchedulePattern(id, new PatternDefinition(name, twelveByThirtySix, positions), archivedAt, version);
    }
}
