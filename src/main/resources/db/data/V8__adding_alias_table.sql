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

CREATE TABLE aliased_entity
(
    id           BIGINT       NOT NULL,
    generic_name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_aliased_entity PRIMARY KEY (id)
);

CREATE TABLE domain_alias
(
    id                  BIGINT       NOT NULL,
    domain_alias_set_id BIGINT       NOT NULL,
    alias               VARCHAR(255) NOT NULL,
    aliased_entity_id   BIGINT       NOT NULL,
    CONSTRAINT pk_domain_alias PRIMARY KEY (id)
);

CREATE TABLE domain_alias_set
(
    id   BIGINT       NOT NULL,
    name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_domain_alias_set PRIMARY KEY (id)
);

ALTER TABLE aliased_entity
    ADD CONSTRAINT uc_aliased_entity_generic_name UNIQUE (generic_name);

ALTER TABLE domain_alias
    ADD CONSTRAINT uc_domain_alias UNIQUE (domain_alias_set_id, alias);

ALTER TABLE domain_alias_set
    ADD CONSTRAINT uc_domain_alias_set_name UNIQUE (name);

ALTER TABLE domain_alias
    ADD CONSTRAINT uc_domain_aliased_entity UNIQUE (domain_alias_set_id, aliased_entity_id);

ALTER TABLE domain_alias
    ADD CONSTRAINT FK_DOMAIN_ALIAS_ON_ALIASED_ENTITY FOREIGN KEY (aliased_entity_id) REFERENCES aliased_entity (id);

ALTER TABLE domain_alias
    ADD CONSTRAINT FK_DOMAIN_ALIAS_ON_DOMAIN_ALIAS_SET FOREIGN KEY (domain_alias_set_id) REFERENCES domain_alias_set (id);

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

ALTER TABLE schedule_aud
    ALTER COLUMN force_save_metrics SET NOT NULL;

ALTER TABLE schedule_aud
    ALTER COLUMN save_build SET NOT NULL;