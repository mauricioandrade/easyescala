package br.com.easyescala.company.service;

import br.com.easyescala.company.HolidayCalendar;
import br.com.easyescala.company.HolidayScope;
import br.com.easyescala.company.HolidayView;
import br.com.easyescala.company.data.EstablishmentHoliday;
import br.com.easyescala.company.data.EstablishmentHoliday.Creation;
import br.com.easyescala.company.data.EstablishmentHoliday.LocalHoliday;
import br.com.easyescala.company.data.EstablishmentHolidayRepository;
import br.com.easyescala.company.data.NationalHolidayRepository;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HolidayService {

    private final EstablishmentService establishments;
    private final NationalHolidayRepository nationalHolidays;
    private final EstablishmentHolidayRepository establishmentHolidays;
    private final HolidayCalendar calendar;
    private final StructureAudit audit;
    private final Clock clock;

    HolidayService(EstablishmentService establishments, NationalHolidayRepository nationalHolidays,
            EstablishmentHolidayRepository establishmentHolidays, HolidayCalendar calendar, StructureAudit audit,
            Clock clock) {
        this.establishments = establishments;
        this.nationalHolidays = nationalHolidays;
        this.establishmentHolidays = establishmentHolidays;
        this.calendar = calendar;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<HolidayView> list(UUID companyId, UUID establishmentId, Year year) {
        establishments.find(companyId, establishmentId);
        return calendar.holidaysFor(establishmentId, year.atDay(1), year.atMonth(12).atEndOfMonth());
    }

    @Transactional
    public HolidayView create(UUID companyId, NewHoliday request, UUID actorId) {
        var establishment = establishments.find(companyId, request.establishmentId());
        var holiday = request.holiday();
        ensureCanAdd(establishment.getId(), holiday);
        var saved = establishmentHolidays.save(new EstablishmentHoliday(establishment, holiday,
                new Creation(actorId, clock.instant())));
        audit.record("holiday.created", companyId, saved.getId());
        return new HolidayView(saved.getId(), saved.getDate(), saved.getName(), saved.getScope());
    }

    @Transactional
    public void delete(UUID companyId, UUID holidayId) {
        var holiday = establishmentHolidays.findByIdAndCompanyId(holidayId, companyId)
                .orElseThrow(NotFoundException::new);
        establishmentHolidays.delete(holiday);
        audit.record("holiday.deleted", companyId, holidayId);
    }

    private void ensureCanAdd(UUID establishmentId, LocalHoliday holiday) {
        if (holiday.scope() == HolidayScope.NATIONAL || isNational(holiday.date())) {
            throw HolidayErrors.national();
        }
        if (establishmentHolidays.existsByEstablishmentIdAndDate(establishmentId, holiday.date())) {
            throw HolidayErrors.alreadyExists();
        }
    }

    public record NewHoliday(UUID establishmentId, LocalHoliday holiday) {
    }

    private boolean isNational(LocalDate date) {
        return nationalHolidays.existsByDate(date);
    }
}
