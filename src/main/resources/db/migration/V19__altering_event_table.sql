ALTER TABLE event_reason_aud
    DROP CONSTRAINT fk2g8s4ufqcxulnb53q5hxjeipx;

ALTER TABLE work_task_aud
    DROP CONSTRAINT fk_work_task_aud_on_idre;

ALTER TABLE event
    DROP CONSTRAINT fke3xt2it3915yyxawy2iss1u2r;

ALTER TABLE work_task
    DROP CONSTRAINT fkktc808n20yblwyaaa1xo1wovf;

ALTER TABLE event
    DROP CONSTRAINT fkojc0u9gj7otwthfuodgbvgguk;


ALTER TABLE event
    ADD title VARCHAR(255);

ALTER TABLE event
    ADD end_date date;

ALTER TABLE event
    ADD end_date_time TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE event
    ADD end_time_zone VARCHAR(255);

ALTER TABLE event
    ADD start_date date;

ALTER TABLE event
    ADD start_date_time TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE event
    ADD start_time_zone VARCHAR(255);

ALTER TABLE event_aud
    ADD title VARCHAR(255);

ALTER TABLE event_aud
    ADD end_date date;

ALTER TABLE event_aud
    ADD end_date_time TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE event_aud
    ADD end_time_zone VARCHAR(255);

ALTER TABLE event_aud
    ADD start_date date;

ALTER TABLE event_aud
    ADD start_date_time TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE event_aud
    ADD start_time_zone VARCHAR(255);



ALTER TABLE calendar
    ADD name VARCHAR(255);

ALTER TABLE calendar_aud
    ADD name VARCHAR(255);

ALTER TABLE work_task_aud
    ADD revtype SMALLINT;


ALTER TABLE work_task_aud
    ADD CONSTRAINT FK_WORK_TASK_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

DROP TABLE event_reason CASCADE;

DROP TABLE event_reason_aud CASCADE;

ALTER TABLE event
    DROP COLUMN event_end;

ALTER TABLE event
    DROP COLUMN event_reason_id;

ALTER TABLE event
    DROP COLUMN event_start;

ALTER TABLE event
    DROP COLUMN name;

ALTER TABLE event
    DROP COLUMN schedule_id;

DROP SEQUENCE event_reason_seq CASCADE;
