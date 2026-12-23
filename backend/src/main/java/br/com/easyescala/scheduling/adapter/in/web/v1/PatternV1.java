package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.PatternPosition;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import java.util.List;
import java.util.UUID;

record PatternV1(UUID id, String name, boolean twelveByThirtySix, List<UUID> positions, boolean archived,
        long version) {

    static PatternV1 from(SchedulePattern pattern) {
        var definition = pattern.definition();
        var positions = definition.positions().stream().map(PatternPosition::shiftId).toList();
        return new PatternV1(pattern.id(), definition.name(), definition.twelveByThirtySix(), positions,
                pattern.isArchived(), pattern.version());
    }
}
