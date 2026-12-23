package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.HolidayScope;
import br.com.easyescala.company.data.EstablishmentHoliday.LocalHoliday;
import br.com.easyescala.company.service.HolidayService.NewHoliday;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

record HolidayRequestV1(@NotNull UUID establishmentId, @NotNull LocalDate date, @NotBlank @Size(max = 80) String name,
        @NotNull HolidayScope scope) {

    NewHoliday toNewHoliday() {
        return new NewHoliday(establishmentId, new LocalHoliday(date, name, scope));
    }
}
