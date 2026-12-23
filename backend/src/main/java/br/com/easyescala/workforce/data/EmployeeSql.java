package br.com.easyescala.workforce.data;

final class EmployeeSql {

    static final String WITH_CURRENT_POSTING_AND_LAST_EMPLOYMENT = """
            from employees e
            cross join lateral (select coalesce(
                (select a.department_id from department_assignments a
                 where a.employee_id = e.id and a.cancelled_at is null and a.start_date <= :today
                 order by a.start_date desc limit 1),
                (select a.department_id from department_assignments a
                 where a.employee_id = e.id and a.cancelled_at is null
                 order by a.start_date limit 1)) as department_id) current_posting
            cross join lateral (select m.dismissal_date from employments m
                 where m.employee_id = e.id order by m.admission_date desc limit 1) last_employment
            """;
    static final String NOT_DISMISSED = "(last_employment.dismissal_date is null"
            + " or last_employment.dismissal_date >= :today)";
    static final String PENDING_POSTING_IN = """
            exists (select 1 from department_assignments p where p.employee_id = e.id and p.cancelled_at is null
                and p.start_date > :today and p.department_id in (%s))
            """;

    private EmployeeSql() {
    }
}
