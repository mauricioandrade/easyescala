package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.PatternDefinition;
import br.com.easyescala.scheduling.domain.PatternPosition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

record PatternRequestV1(
        @NotBlank @Size(max = 60) String name,
        @NotNull Boolean twelveByThirtySix,
        @NotEmpty @Size(max = PatternDefinition.MAX_POSITIONS) List<UUID> positions) {

    PatternDefinition toDefinition() {
        var cycle = positions.stream().map(PatternPosition::new).toList();
        return new PatternDefinition(name, twelveByThirtySix, cycle);
    }
}
