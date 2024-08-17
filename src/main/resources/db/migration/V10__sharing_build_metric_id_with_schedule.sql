ALTER TABLE queue_tree_node
    DROP CONSTRAINT fk7eeeihyr50p5i4a4ctxp339n8;

ALTER TABLE organization_aud
    DROP CONSTRAINT fk_organization_aud_on_idre;

ALTER TABLE person_aud
    DROP CONSTRAINT fk_person_aud_on_idre;

ALTER TABLE provider_role_aud
    DROP CONSTRAINT fk_provider_role_aud_on_idre;

ALTER TABLE user_role_aud
    DROP CONSTRAINT fk_user_role_aud_on_idre;

ALTER TABLE work_task_aud
    DROP CONSTRAINT fk_work_task_aud_on_idre;

ALTER TABLE work_project_series_metric
    DROP CONSTRAINT fkm6k9k21v48mh7p0vcdm3qr9c4;

ALTER TABLE organization_aud
    ADD CONSTRAINT FK_ORGANIZATION_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES party_aud (id, rev);

ALTER TABLE person_aud
    ADD CONSTRAINT FK_PERSON_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES party_aud (id, rev);

ALTER TABLE provider_role_aud
    ADD CONSTRAINT FK_PROVIDER_ROLE_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES role_aud (id, rev);

ALTER TABLE user_role_aud
    ADD CONSTRAINT FK_USER_ROLE_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES role_aud (id, rev);

ALTER TABLE work_task_aud
    ADD CONSTRAINT FK_WORK_TASK_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES event_reason_aud (id, rev);

ALTER TABLE build_metric
    DROP COLUMN id;

ALTER TABLE queue_tree_node
    DROP COLUMN build_metric_id;

ALTER TABLE queue_tree_node
    ADD build_metric_id BIGINT NOT NULL;

ALTER TABLE queue_tree_node
    ADD CONSTRAINT uc_queue_tree_node_node_number UNIQUE (build_metric_id);

ALTER TABLE queue_tree_node
    ADD CONSTRAINT FK_QUEUE_TREE_NODE_ON_BUILD_METRIC FOREIGN KEY (build_metric_id) REFERENCES build_metric (schedule_id);

ALTER TABLE work_project_series_metric
    DROP COLUMN build_metric_id;

ALTER TABLE work_project_series_metric
    ADD build_metric_id BIGINT NOT NULL;

ALTER TABLE work_project_series_metric
    ADD CONSTRAINT FK_WORK_PROJECT_SERIES_METRIC_ON_BUILD_METRIC FOREIGN KEY (build_metric_id) REFERENCES build_metric (schedule_id);

ALTER TABLE build_metric
    ADD CONSTRAINT pk_build_metric PRIMARY KEY (schedule_id);
