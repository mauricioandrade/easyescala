ALTER TABLE shifts
    DROP CONSTRAINT ck_shifts_times,
    DROP CONSTRAINT ck_shifts_sunday_times,
    ADD CONSTRAINT ck_shifts_sunday_times CHECK ((sunday_start_minute IS NULL) = (sunday_end_minute IS NULL));
