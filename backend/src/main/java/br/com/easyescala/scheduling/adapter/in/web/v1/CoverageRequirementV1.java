package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.CoverageRequirement;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;

record CoverageRequirementV1(
        @NotNull UUID shiftId,
        @NotNull @PositiveOrZero @Max(MAX_PEOPLE) Integer weekday,
        @NotNull @PositiveOrZero @Max(MAX_PEOPLE) Integer saturday,
        @NotNull @PositiveOrZero @Max(MAX_PEOPLE) Integer sunday,
        @NotNull @PositiveOrZero @Max(MAX_PEOPLE) Integer holiday) {

    static final int MAX_PEOPLE = 999;

    static CoverageRequirementV1 from(CoverageRequirement item) {
        return new CoverageRequirementV1(item.shiftId(), item.weekday(), item.saturday(), item.sunday(),
                item.holiday());
    }

    CoverageRequirement toRequirement() {
        return new CoverageRequirement(shiftId, weekday, saturday, sunday, holiday);
    }
}
