package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.domain.BreakSlots;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.ShiftDefinition;
import br.com.easyescala.scheduling.domain.ShiftTimes;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "shifts")
class ShiftEntity {

    @Id
    private UUID id;
    private UUID companyId;
    private String code;
    private String name;
    private int startMinute;
    private int endMinute;
    private Integer sundayStartMinute;
    private Integer sundayEndMinute;
    private int breakMinutes;
    @JdbcTypeCode(SqlTypes.ARRAY)
    private List<Integer> breakSlotMinutes = List.of();
    private Instant archivedAt;
    private Instant createdAt;
    @Version
    private long version;

    protected ShiftEntity() {
    }

    ShiftEntity(UUID companyId, Shift shift, Instant createdAt) {
        this.id = shift.id();
        this.companyId = companyId;
        this.createdAt = createdAt;
        apply(shift);
    }

    void apply(Shift shift) {
        var definition = shift.definition();
        code = definition.code();
        name = definition.name();
        startMinute = MinuteOfDay.of(definition.regular().start());
        endMinute = MinuteOfDay.of(definition.regular().end());
        var sunday = definition.sundayAndHoliday();
        sundayStartMinute = sunday == null ? null : MinuteOfDay.of(sunday.start());
        sundayEndMinute = sunday == null ? null : MinuteOfDay.of(sunday.end());
        breakMinutes = (int) definition.breakDuration().toMinutes();
        breakSlotMinutes = definition.breakSlots().starts().stream().map(MinuteOfDay::of).toList();
        archivedAt = shift.archivedAt();
    }

    Shift toDomain() {
        var regular = new ShiftTimes(MinuteOfDay.toTime(startMinute), MinuteOfDay.toTime(endMinute));
        var sunday = sundayStartMinute == null ? null
                : new ShiftTimes(MinuteOfDay.toTime(sundayStartMinute), MinuteOfDay.toTime(sundayEndMinute));
        var slots = new BreakSlots(breakSlotMinutes.stream().map(MinuteOfDay::toTime).toList());
        var definition = new ShiftDefinition(code, name, regular, sunday, Duration.ofMinutes(breakMinutes), slots);
        return new Shift(id, definition, archivedAt, version);
    }
}
