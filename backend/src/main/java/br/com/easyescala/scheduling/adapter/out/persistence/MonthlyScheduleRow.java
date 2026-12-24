package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.MonthlySchedule.Publication;
import br.com.easyescala.scheduling.domain.ScheduleStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

final class MonthlyScheduleRow {

    static final String SELECT = "SELECT id, department_id, month, status, version_number, published_at, "
            + "published_by, version FROM monthly_schedules "
            + "WHERE company_id = ? AND department_id = ? AND month = ? AND status <> 'SUPERSEDED'";

    private MonthlyScheduleRow() {
    }

    static MonthlySchedule toSchedule(ResultSet row) throws SQLException {
        var publishedAt = row.getTimestamp("published_at");
        var publication = publishedAt == null ? null
                : new Publication(publishedAt.toInstant(), row.getObject("published_by", UUID.class));
        return new MonthlySchedule(row.getObject("id", UUID.class), row.getObject("department_id", UUID.class),
                YearMonth.from(row.getObject("month", LocalDate.class)),
                ScheduleStatus.valueOf(row.getString("status")), row.getInt("version_number"), publication,
                row.getLong("version"));
    }
}
