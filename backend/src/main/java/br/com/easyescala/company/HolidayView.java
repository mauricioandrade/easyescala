package br.com.easyescala.company;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A holiday of an establishment. National holidays have no id, because they cannot be removed.
 */
public record HolidayView(UUID id, LocalDate date, String name, HolidayScope scope) {
}
