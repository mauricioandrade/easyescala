ALTER TABLE labor_policies
    ADD COLUMN min_inter_shift_rest_minutes   int,
    ADD COLUMN max_consecutive_work_days      int,
    ADD COLUMN min_weekly_rest_days           int,
    ADD COLUMN long_shift_threshold_minutes   int,
    ADD COLUMN long_break_min_minutes         int,
    ADD COLUMN long_break_max_minutes         int,
    ADD COLUMN short_shift_threshold_minutes  int,
    ADD COLUMN short_break_min_minutes        int,
    ADD COLUMN sunday_off_max_weeks_commerce  int,
    ADD COLUMN sunday_off_weeks_other         int,
    ADD COLUMN night_start_minute             int,
    ADD COLUMN night_end_minute               int,
    ADD COLUMN night_hour_seconds             int,
    ADD COLUMN twelve_by_thirty_six_holiday_compensated boolean,
    ADD COLUMN rule_sources                   jsonb;

UPDATE labor_policies
SET min_inter_shift_rest_minutes  = 660,
    max_consecutive_work_days     = 6,
    min_weekly_rest_days          = CASE WHEN valid_from < DATE '2026-12-16' THEN 1 ELSE 2 END,
    long_shift_threshold_minutes  = 360,
    long_break_min_minutes        = 60,
    long_break_max_minutes        = 120,
    short_shift_threshold_minutes = 240,
    short_break_min_minutes       = 15,
    sunday_off_max_weeks_commerce = 3,
    sunday_off_weeks_other        = 4,
    night_start_minute            = 1320,
    night_end_minute              = 300,
    night_hour_seconds            = 3150,
    twelve_by_thirty_six_holiday_compensated = true,
    rule_sources                  = jsonb_build_object(
        'INTER_SHIFT_REST', 'CLT art. 66',
        'CONSECUTIVE_WORK_DAYS', 'Lei 605/1949 e OJ 410 da SDI-1 do TST',
        'WEEKLY_REST', CASE WHEN valid_from < DATE '2026-12-16'
            THEN 'Constituição Federal, art. 7º, XV, e Lei 605/1949'
            ELSE 'Emenda Constitucional 141/2026' END,
        'WEEKLY_HOURS', legal_source,
        'MONTHLY_AVERAGE', CASE WHEN valid_from < DATE '2026-12-16'
            THEN legal_source ELSE 'Portaria MTE 2.041/2026, art. 8º' END,
        'INTRA_SHIFT_BREAK', 'CLT art. 71',
        'SUNDAY_OFF', 'Portaria MTE 2.041/2026',
        'HOLIDAY_COMPENSATION', 'Lei 605/1949, art. 9º, e Súmula 146 do TST',
        'NIGHT_HOURS', 'CLT art. 73');

ALTER TABLE labor_policies
    ALTER COLUMN min_inter_shift_rest_minutes SET NOT NULL,
    ALTER COLUMN max_consecutive_work_days SET NOT NULL,
    ALTER COLUMN min_weekly_rest_days SET NOT NULL,
    ALTER COLUMN long_shift_threshold_minutes SET NOT NULL,
    ALTER COLUMN long_break_min_minutes SET NOT NULL,
    ALTER COLUMN long_break_max_minutes SET NOT NULL,
    ALTER COLUMN short_shift_threshold_minutes SET NOT NULL,
    ALTER COLUMN short_break_min_minutes SET NOT NULL,
    ALTER COLUMN sunday_off_max_weeks_commerce SET NOT NULL,
    ALTER COLUMN sunday_off_weeks_other SET NOT NULL,
    ALTER COLUMN night_start_minute SET NOT NULL,
    ALTER COLUMN night_end_minute SET NOT NULL,
    ALTER COLUMN night_hour_seconds SET NOT NULL,
    ALTER COLUMN twelve_by_thirty_six_holiday_compensated SET NOT NULL,
    ALTER COLUMN rule_sources SET NOT NULL,
    ADD CONSTRAINT ck_labor_policies_night_minutes
        CHECK (night_start_minute BETWEEN 0 AND 1439 AND night_end_minute BETWEEN 0 AND 1439);
