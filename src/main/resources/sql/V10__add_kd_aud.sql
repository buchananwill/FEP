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

CREATE TABLE knowledge_domain_closure_aud
(
    rev       INTEGER NOT NULL,
    revtype   SMALLINT,
    id        BIGINT  NOT NULL,
    parent_id BIGINT,
    weighting FLOAT,
    depth     INTEGER,
    child_id  BIGINT,
    CONSTRAINT pk_knowledge_domain_closure_aud PRIMARY KEY (rev, id)
);

ALTER TABLE knowledge_domain_closure_aud
    ADD CONSTRAINT FK_KNOWLEDGE_DOMAIN_CLOSURE_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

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
