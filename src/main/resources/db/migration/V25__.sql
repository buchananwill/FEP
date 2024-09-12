ALTER TABLE work_task_series_enrollment
    ADD work_project_series_enrollment_id BIGINT;

ALTER TABLE work_task_series_enrollment_aud
    ADD work_project_series_enrollment_id BIGINT;

ALTER TABLE work_task_series_unit_enrollment
    ADD work_task_series_enrollment_id BIGINT;

ALTER TABLE work_task_series_unit_enrollment
    ALTER COLUMN work_task_series_enrollment_id SET NOT NULL;

ALTER TABLE work_task_series_unit_enrollment_aud
    ADD work_task_series_enrollment_id BIGINT;


ALTER TABLE work_task_series_enrollment
    ADD CONSTRAINT FK_WORKTASKSERIESENROLLMENT_ON_WORKPROJECTSERIESENROLLMENT FOREIGN KEY (work_project_series_enrollment_id) REFERENCES work_project_series_enrollment (id);

ALTER TABLE work_task_series_unit_enrollment
    ADD CONSTRAINT FK_WORKTASKSERIESUNITENROLLMENT_ON_WORKTASKSERIESENROLLMENT FOREIGN KEY (work_task_series_enrollment_id) REFERENCES work_task_series_enrollment (id);
