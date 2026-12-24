ALTER TABLE labor_policies
    ADD COLUMN daily_limit_minutes                      int,
    ADD COLUMN twelve_by_thirty_six_daily_limit_minutes int;

UPDATE labor_policies
SET daily_limit_minutes                      = 600,
    twelve_by_thirty_six_daily_limit_minutes = 720,
    rule_sources                             = rule_sources || '{"DAILY_HOURS": "CLT arts. 59 e 59-A"}';

ALTER TABLE labor_policies
    ALTER COLUMN daily_limit_minutes SET NOT NULL,
    ALTER COLUMN twelve_by_thirty_six_daily_limit_minutes SET NOT NULL;
