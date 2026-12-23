package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.BreakSlots;
import br.com.easyescala.scheduling.domain.ScheduleDataException;
import br.com.easyescala.scheduling.domain.ShiftDefinition;
import br.com.easyescala.scheduling.domain.ShiftTimes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

record ShiftRequestV1(
        @NotBlank @Size(max = 6) @Pattern(regexp = "^\\s*[A-Za-z0-9]+\\s*$", message = "Use só letras e números.")
        String code,
        @NotBlank @Size(max = 60) String name,
        @NotNull LocalTime start,
        @NotNull LocalTime end,
        LocalTime sundayStart,
        LocalTime sundayEnd,
        @NotNull @PositiveOrZero Integer breakMinutes,
        @NotNull @Size(max = BreakSlots.MAX_SLOTS) List<@NotNull LocalTime> breakSlots) {

    private static final String SUNDAY_TYPE = "invalid-shift-times";

    ShiftDefinition toDefinition() {
        return new ShiftDefinition(code, name, new ShiftTimes(start, end), sundayTimes(),
                Duration.ofMinutes(breakMinutes), new BreakSlots(breakSlots));
    }

    private ShiftTimes sundayTimes() {
        if (sundayStart == null && sundayEnd == null) {
            return null;
        }
        if (sundayStart == null || sundayEnd == null) {
            throw new ScheduleDataException(SUNDAY_TYPE, "sundayEnd",
                    "Informe o início e o fim do horário de domingo e feriado.");
        }
        try {
            return new ShiftTimes(sundayStart, sundayEnd);
        } catch (ScheduleDataException invalid) {
            throw new ScheduleDataException(SUNDAY_TYPE, "sundayEnd", invalid.getMessage());
        }
    }
}
