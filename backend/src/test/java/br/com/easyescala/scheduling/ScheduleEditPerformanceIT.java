package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.WorkforceSql;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class ScheduleEditPerformanceIT extends ScheduleIntegrationTest {

    private static final YearMonth MARCH = YearMonth.of(2027, 3);
    private static final int EMPLOYEES = 50;
    private static final int ATTEMPTS = 3;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldChangeWholeMonthOfFiftyEmployeesInUnderOneSecond() throws Exception {
        new WorkforceSql(jdbcClient).insertEmployees(owner.companyId(), pista, EMPLOYEES);
        var grid = ScheduleApi.generate(admin, pista, MARCH.toString());
        var changes = everyDayOf(Json.<List<String>>read(grid, "$.rows[*].employeeId"));
        var durations = new ArrayList<Duration>();

        for (var attempt = 0; attempt < ATTEMPTS; attempt++) {
            durations.add(timeToEdit("\"" + attempt + "\"", changes));
        }

        assertThat(changes).hasSize(EMPLOYEES * MARCH.lengthOfMonth());
        assertThat(durations).as("fastest of %s", durations).anyMatch(time -> time.toMillis() < 1000);
    }

    private Duration timeToEdit(String etag, String[] changes) throws Exception {
        var startedAt = System.nanoTime();
        var result = ScheduleApi.edit(admin, ScheduleApi.path(pista, MARCH.toString()), etag, changes);
        var elapsed = Duration.ofNanos(System.nanoTime() - startedAt);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return elapsed;
    }

    private String[] everyDayOf(List<String> employeeIds) {
        return employeeIds.stream().flatMap(id -> IntStream.rangeClosed(1, MARCH.lengthOfMonth())
                .mapToObj(MARCH::atDay).map(date -> change(UUID.fromString(id), date))).toArray(String[]::new);
    }

    private String change(UUID employeeId, LocalDate date) {
        return date.getDayOfMonth() % 7 < 2 ? ScheduleApi.off(employeeId, date.toString(), "REST")
                : ScheduleApi.work(employeeId, date.toString(), morning);
    }
}
