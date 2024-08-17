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

ALTER TABLE node_assignment_feasibility
    DROP CONSTRAINT fkcxsnt0ilv1ax69l925mi0x8r1;

ALTER TABLE node_assignment_feasibility
    ADD CONSTRAINT FK_NODE_ASSIGNMENT_FEASIBILITY_ON_WORK_SCHEMA_NODE_ASSIGNMENT FOREIGN KEY (work_schema_node_assignment_id) REFERENCES work_schema_node_assignment (organization_id);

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

ALTER TABLE work_schema_node_assignment
    DROP COLUMN id;

DROP SEQUENCE work_schema_node_assignment_seq CASCADE;

ALTER TABLE work_schema_node_assignment
    ADD CONSTRAINT pk_work_schema_node_assignment PRIMARY KEY (organization_id);
