CREATE TABLE work_task_series_enrollment_aud
(
    rev                 INTEGER NOT NULL,
    revtype             SMALLINT,
    id                  BIGINT  NOT NULL,
    user_role_id        BIGINT,
    work_task_series_id BIGINT,
    CONSTRAINT pk_work_task_series_enrollment_aud PRIMARY KEY (rev, id)
);

ALTER TABLE work_task_series_enrollment_aud
    ADD CONSTRAINT FK_WORK_TASK_SERIES_ENROLLMENT_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);