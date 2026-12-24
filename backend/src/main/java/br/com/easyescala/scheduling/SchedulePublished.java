package br.com.easyescala.scheduling;

import java.time.YearMonth;
import java.util.UUID;

/**
 * The schedule of a department in a month became visible to its employees.
 */
public record SchedulePublished(UUID companyId, UUID scheduleId, UUID departmentId, YearMonth month) {
}
