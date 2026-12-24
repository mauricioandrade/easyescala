package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.shared.tenant.AccessScope;

/**
 * Reads the schedule of a department, for the admin and the managers of the department.
 */
public interface ViewScheduleUseCase {

    ScheduleView view(AccessScope scope, ScheduleRef schedule);
}
