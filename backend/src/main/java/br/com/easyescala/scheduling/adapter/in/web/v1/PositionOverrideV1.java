package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.PatternPosition;
import br.com.easyescala.scheduling.domain.PositionOverride;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record PositionOverrideV1(@NotNull Integer position, UUID shiftId) {

    static PositionOverrideV1 from(PositionOverride override) {
        return new PositionOverrideV1(override.position(), override.value().shiftId());
    }

    PositionOverride toOverride() {
        return new PositionOverride(position, new PatternPosition(shiftId));
    }
}
