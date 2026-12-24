package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.HolidayBalanceUseCase.NewOpening;
import br.com.easyescala.scheduling.domain.holiday.HolidayOpening;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

record HolidayOpeningV1(
        @NotNull LocalDate asOf,
        @NotNull @PositiveOrZero @Max(365) Integer owedDays,
        @NotNull @PositiveOrZero @Max(365) Integer holidaysWorkedInYear,
        @Size(max = 500) String note) {

    NewOpening toNewOpening() {
        return new NewOpening(new HolidayOpening(asOf, owedDays, holidaysWorkedInYear), note);
    }
}
