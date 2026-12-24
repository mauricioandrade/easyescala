package br.com.easyescala.scheduling.application.port.out;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public interface HolidayPort {

    /**
     * Names of the holidays of an establishment by date, both ends inclusive.
     */
    Map<LocalDate, String> holidaysBetween(UUID establishmentId, LocalDate from, LocalDate to);
}
