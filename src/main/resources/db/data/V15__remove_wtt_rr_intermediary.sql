ALTER TABLE work_task_type_resource_requirement_aud
    DROP CONSTRAINT fk1wo3yyf72cdqmwkxu23ay5a75;

ALTER TABLE work_task_type
    DROP CONSTRAINT fkh49tbo7ws0cqp9ft5og19snc8;

ALTER TABLE resource_requirement_item
    DROP CONSTRAINT fkm83gh13bmqaw1gn6r0inoltww;

ALTER TABLE resource_requirement_item
    ADD work_task_type_id BIGINT;

ALTER TABLE resource_requirement_item
    ALTER COLUMN work_task_type_id SET NOT NULL;

ALTER TABLE resource_requirement_item_aud
    ADD work_task_type_id BIGINT;

ALTER TABLE work_task_series_unit
    ADD CONSTRAINT uc_worktaskseriesunit UNIQUE (work_task_series_id, cycle_subspan_id);

ALTER TABLE resource_requirement_item
    ADD CONSTRAINT FK_RESOURCE_REQUIREMENT_ITEM_ON_WORK_TASK_TYPE FOREIGN KEY (work_task_type_id) REFERENCES work_task_type (id);

DROP TABLE work_task_type_resource_requirement CASCADE;

DROP TABLE work_task_type_resource_requirement_aud CASCADE;

ALTER TABLE resource_requirement_item
    DROP COLUMN number_required;

ALTER TABLE resource_requirement_item
    DROP COLUMN work_task_type_resource_requirement_id;

ALTER TABLE work_task_type
    DROP COLUMN work_task_type_resource_requirement_id;

DROP SEQUENCE work_task_type_resource_requirement_seq CASCADE;
