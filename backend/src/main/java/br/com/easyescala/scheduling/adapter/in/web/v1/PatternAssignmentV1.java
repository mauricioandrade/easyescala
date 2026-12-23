package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.PatternAssignment;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

record PatternAssignmentV1(UUID id, UUID patternId, String patternName, LocalDate anchorDate, LocalDate validFrom,
        LocalDate validTo, List<PositionOverrideV1> overrides) {

    static PatternAssignmentV1 from(PatternAssignment assignment) {
        var pattern = assignment.pattern();
        var validity = assignment.validity();
        return new PatternAssignmentV1(assignment.id(), pattern.id(), pattern.definition().name(),
                assignment.anchor(), validity.from(), validity.to(),
                assignment.overrides().stream().map(PositionOverrideV1::from).toList());
    }
}
