package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.HolidayScope;
import br.com.easyescala.company.HolidayView;
import java.time.LocalDate;
import java.util.UUID;

record HolidayV1(UUID id, LocalDate date, String name, HolidayScope scope) {

    static HolidayV1 from(HolidayView view) {
        return new HolidayV1(view.id(), view.date(), view.name(), view.scope());
    }
}
