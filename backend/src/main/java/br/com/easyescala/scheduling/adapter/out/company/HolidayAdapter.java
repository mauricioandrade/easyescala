package br.com.easyescala.scheduling.adapter.out.company;

import br.com.easyescala.company.HolidayCalendar;
import br.com.easyescala.company.HolidayView;
import br.com.easyescala.scheduling.application.port.out.HolidayPort;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class HolidayAdapter implements HolidayPort {

    private final HolidayCalendar calendar;

    HolidayAdapter(HolidayCalendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public Map<LocalDate, String> holidaysBetween(UUID establishmentId, LocalDate from, LocalDate to) {
        return calendar.holidaysFor(establishmentId, from, to).stream()
                .collect(Collectors.toMap(HolidayView::date, HolidayView::name, (national, local) -> national));
    }
}
