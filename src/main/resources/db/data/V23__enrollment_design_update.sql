ALTER TABLE work_task_series_unit
    DROP CONSTRAINT fkhndu27vsgdwetvcfhy5hujcdh;

ALTER TABLE work_task_series_unit_enrollment
    DROP CONSTRAINT fkj91dym5oskamuev6wsqhurfl7;

CREATE SEQUENCE IF NOT EXISTS email_address_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS work_task_series_enrollment_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE email_address
(
    id    BIGINT       NOT NULL,
    email VARCHAR(255) NOT NULL,
    CONSTRAINT pk_email_address PRIMARY KEY (id)
);

CREATE TABLE work_task_series_enrollment
(
    id                  BIGINT NOT NULL,
    user_role_id        BIGINT NOT NULL,
    work_task_series_id BIGINT NOT NULL,
    CONSTRAINT pk_work_task_series_enrollment PRIMARY KEY (id)
);

ALTER TABLE work_task_series_unit_enrollment
    ADD work_task_series_unit_id BIGINT;

ALTER TABLE work_task_series_unit_enrollment
    ALTER COLUMN work_task_series_unit_id SET NOT NULL;

ALTER TABLE work_task_series_unit_enrollment_aud
    ADD work_task_series_unit_id BIGINT;

ALTER TABLE email_address
    ADD CONSTRAINT uc_email_address_email UNIQUE (email);

ALTER TABLE work_task_series_enrollment
    ADD CONSTRAINT FK_WORK_TASK_SERIES_ENROLLMENT_ON_USERROLE FOREIGN KEY (user_role_id) REFERENCES user_role (id);

ALTER TABLE work_task_series_enrollment
    ADD CONSTRAINT FK_WORK_TASK_SERIES_ENROLLMENT_ON_WORK_TASK_SERIES FOREIGN KEY (work_task_series_id) REFERENCES work_task_series (id);

ALTER TABLE work_task_series_unit_enrollment
    ADD CONSTRAINT FK_WORK_TASK_SERIES_UNIT_ENROLLMENT_ON_WORK_TASK_SERIES_UNIT FOREIGN KEY (work_task_series_unit_id) REFERENCES work_task_series_unit (id);

ALTER TABLE work_task_series_unit
    DROP COLUMN party_id;

ALTER TABLE work_task_series_unit_enrollment
    DROP COLUMN work_project_series_enrollment_id;

ALTER TABLE work_project_series_enrollment
    ALTER COLUMN work_project_series_id SET NOT NULL;

ALTER TABLE work_task_series_unit
    ADD CONSTRAINT uc_work_task_series_unit UNIQUE (work_task_series_id, cycle_subspan_id);