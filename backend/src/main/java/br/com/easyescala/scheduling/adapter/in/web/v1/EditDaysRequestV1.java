package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.DayChange;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.DayRef;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

record EditDaysRequestV1(@NotEmpty @Size(max = MAX_CHANGES) List<@NotNull @Valid DayChangeV1> changes) {

    static final int MAX_CHANGES = 2000;

    List<DayChange> toChanges() {
        return changes.stream().map(DayChangeV1::toChange).toList();
    }

    record DayChangeV1(@NotNull UUID employeeId, @NotNull LocalDate date, @NotNull DayKind kind, UUID shiftId,
            LocalTime breakStart) {

        private DayChange toChange() {
            return new DayChange(new DayRef(employeeId, date), kind, shiftId, breakStart);
        }
    }
}
