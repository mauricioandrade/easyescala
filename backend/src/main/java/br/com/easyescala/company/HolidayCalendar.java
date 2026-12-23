package br.com.easyescala.company;

import br.com.easyescala.company.data.EstablishmentHoliday;
import br.com.easyescala.company.data.EstablishmentHolidayRepository;
import br.com.easyescala.company.data.NationalHoliday;
import br.com.easyescala.company.data.NationalHolidayRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Holidays that apply to an establishment: national ones plus its state and municipal ones.
 * The caller must have checked that the establishment belongs to the company in the access scope.
 */
@Service
@Transactional(readOnly = true)
public class HolidayCalendar {

    private final NationalHolidayRepository nationalHolidays;
    private final EstablishmentHolidayRepository establishmentHolidays;

    HolidayCalendar(NationalHolidayRepository nationalHolidays,
            EstablishmentHolidayRepository establishmentHolidays) {
        this.nationalHolidays = nationalHolidays;
        this.establishmentHolidays = establishmentHolidays;
    }

    /**
     * Holidays between the two dates (inclusive), sorted by date.
     */
    public List<HolidayView> holidaysFor(UUID establishmentId, LocalDate from, LocalDate to) {
        var national = nationalHolidays.findByDateBetween(from, to).stream().map(HolidayCalendar::toView);
        var local = establishmentHolidays.findByEstablishmentIdAndDateBetween(establishmentId, from, to).stream()
                .map(HolidayCalendar::toView);
        return Stream.concat(national, local).sorted(Comparator.comparing(HolidayView::date)).toList();
    }

    private static HolidayView toView(NationalHoliday holiday) {
        return new HolidayView(null, holiday.getDate(), holiday.getName(), HolidayScope.NATIONAL);
    }

    private static HolidayView toView(EstablishmentHoliday holiday) {
        return new HolidayView(holiday.getId(), holiday.getDate(), holiday.getName(), holiday.getScope());
    }
}
