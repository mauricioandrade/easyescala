package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.MonthlySchedule;
import java.util.UUID;

public interface EventPort {

    void schedulePublished(UUID companyId, MonthlySchedule schedule);
}
