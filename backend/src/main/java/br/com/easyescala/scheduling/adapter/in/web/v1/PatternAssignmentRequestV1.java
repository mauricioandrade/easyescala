package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.AssignPatternUseCase.NewAssignment;
import br.com.easyescala.scheduling.domain.PatternDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

record PatternAssignmentRequestV1(
        @NotNull UUID patternId,
        @NotNull LocalDate anchorDate,
        @NotNull LocalDate validFrom,
        @NotNull @Size(max = PatternDefinition.MAX_POSITIONS) List<@NotNull @Valid PositionOverrideV1> overrides) {

    NewAssignment toNewAssignment(UUID employeeId) {
        return new NewAssignment(employeeId, patternId, anchorDate, validFrom,
                overrides.stream().map(PositionOverrideV1::toOverride).toList());
    }
}
