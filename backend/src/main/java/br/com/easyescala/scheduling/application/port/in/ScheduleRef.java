package br.com.easyescala.scheduling.application.port.in;

import java.time.YearMonth;
import java.util.UUID;

/**
 * The schedule of a department in a month.
 */
public record ScheduleRef(UUID departmentId, YearMonth month) {
}
