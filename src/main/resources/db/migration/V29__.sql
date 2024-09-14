
DROP SEQUENCE carousel_option_seq CASCADE;

ALTER TABLE carousel_aud
    ALTER COLUMN work_schema_node_id SET NOT NULL;

ALTER TABLE carousel_aud
    DROP CONSTRAINT carousel_aud_pkey;

ALTER TABLE carousel_aud
    DROP COLUMN id;

ALTER TABLE carousel_group_aud
    ALTER COLUMN work_schema_node_id SET NOT NULL;

ALTER TABLE carousel_option_aud
    ALTER COLUMN work_schema_node_id SET NOT NULL;

ALTER TABLE carousel_aud
    ADD CONSTRAINT pk_carousel_aud PRIMARY KEY (rev, work_schema_node_id);

ALTER TABLE carousel_group_aud
    DROP CONSTRAINT carousel_group_aud_pkey;

ALTER TABLE carousel_group_aud
    ADD CONSTRAINT pk_carousel_group_aud PRIMARY KEY (rev, work_schema_node_id);

ALTER TABLE carousel_option_aud
    DROP CONSTRAINT carousel_option_aud_pkey;

ALTER TABLE carousel_option_aud
    ADD CONSTRAINT pk_carousel_option_aud PRIMARY KEY (rev, work_schema_node_id);

ALTER TABLE carousel_option
    drop CONSTRAINT uc_1eb60f26d369ec9b69aa200bb;

ALTER TABLE carousel_option
    add CONSTRAINT uc_carousel_option_per_carousel UNIQUE (carousel_id, work_project_series_schema_id);

ALTER TABLE carousel_group_option
    DROP CONSTRAINT uc_carousel_group_option;

ALTER TABLE carousel_group_option
    ADD CONSTRAINT uc_carousel_group_option_per_group UNIQUE (carousel_group_id, work_project_series_schema_id);

ALTER TABLE carousel_order
    ADD CONSTRAINT uc_carousel_order UNIQUE (carousel_group_id, user_role_id);

