package br.com.easyescala.scheduling.adapter.out.event;

import br.com.easyescala.scheduling.SchedulePublished;
import br.com.easyescala.scheduling.application.port.out.EventPort;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
class EventAdapter implements EventPort {

    private final ApplicationEventPublisher events;

    EventAdapter(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void schedulePublished(UUID companyId, MonthlySchedule schedule) {
        events.publishEvent(new SchedulePublished(companyId, schedule.id(), schedule.departmentId(), schedule.month()));
    }
}
