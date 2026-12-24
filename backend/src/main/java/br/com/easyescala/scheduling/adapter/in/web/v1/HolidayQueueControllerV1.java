package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.HolidayQueueUseCase;
import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.shared.tenant.TenantContext;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/schedules/{departmentId}/{month}/holiday-queue")
class HolidayQueueControllerV1 {

    private final HolidayQueueUseCase holidayQueue;

    HolidayQueueControllerV1(HolidayQueueUseCase holidayQueue) {
        this.holidayQueue = holidayQueue;
    }

    @GetMapping
    HolidayQueueV1 suggest(@PathVariable UUID departmentId, @PathVariable YearMonth month,
            @RequestParam LocalDate date) {
        var scope = TenantContext.scope().orElseThrow();
        return HolidayQueueV1.from(holidayQueue.suggest(scope, new ScheduleRef(departmentId, month), date));
    }
}
