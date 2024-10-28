

ALTER TABLE work_project_series_schema_aud
    DROP CONSTRAINT pk_work_project_series_schema_aud;

ALTER TABLE work_project_series_schema_aud
    ADD CONSTRAINT pk_work_project_series_schema_aud PRIMARY KEY (rev, id);

ALTER TABLE work_project_series_schema
    DROP COLUMN work_project_bandwidth;

ALTER TABLE cycle
    ALTER COLUMN cycle_day_zero SET NOT NULL;
