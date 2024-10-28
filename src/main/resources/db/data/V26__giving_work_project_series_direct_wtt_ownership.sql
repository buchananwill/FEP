ALTER TABLE work_project_series
    ADD work_task_type_id BIGINT;

ALTER TABLE work_project_series
    ALTER COLUMN work_task_type_id SET NOT NULL;

ALTER TABLE work_project_series_aud
    ADD work_task_type_id BIGINT;

ALTER TABLE work_project_series
    ADD CONSTRAINT FK_WORK_PROJECT_SERIES_ON_WORK_TASK_TYPE FOREIGN KEY (work_task_type_id) REFERENCES work_task_type (id);

