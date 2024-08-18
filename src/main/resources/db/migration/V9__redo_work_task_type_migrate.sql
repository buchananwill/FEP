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

ALTER TABLE work_task_type_closure_aud
    DROP CONSTRAINT fkh8gcxekctp5nnfgn9ta1v8c1a;

ALTER TABLE work_task_type_closure
    DROP CONSTRAINT fkjovvog5dslxdsa915mnyaw6vt;

ALTER TABLE knowledge_domain
    DROP CONSTRAINT fkn0g5vje0ercqkek5px85qb13i;

ALTER TABLE work_task_type_closure
    DROP CONSTRAINT fkq8tm3fq8hgu4wn4btar2lt8ne;

CREATE SEQUENCE IF NOT EXISTS knowledge_domain_closure_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS work_task_type_name_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE knowledge_domain_aud
(
    rev        INTEGER NOT NULL,
    revtype    SMALLINT,
    id         BIGINT  NOT NULL,
    short_code VARCHAR(2),
    name       VARCHAR(255),
    CONSTRAINT pk_knowledge_domain_aud PRIMARY KEY (rev, id)
);

CREATE TABLE knowledge_domain_closure
(
    id        BIGINT  NOT NULL,
    parent_id BIGINT  NOT NULL,
    weighting FLOAT   NOT NULL,
    depth     INTEGER NOT NULL,
    child_id  BIGINT  NOT NULL,
    CONSTRAINT pk_knowledge_domain_closure PRIMARY KEY (id)
);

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

CREATE TABLE knowledge_level_aud
(
    rev                 INTEGER NOT NULL,
    revtype             SMALLINT,
    name                VARCHAR(255),
    id                  BIGINT  NOT NULL,
    level_ordinal       INTEGER,
    knowledge_level_series_id BIGINT,
    CONSTRAINT pk_knowledge_level_aud PRIMARY KEY (rev, id)
);

CREATE TABLE knowledge_level_series_aud
(
    rev                        INTEGER NOT NULL,
    revtype                    SMALLINT,
    name                       VARCHAR(255),
    id                         BIGINT  NOT NULL,
    knowledge_level_descriptor VARCHAR(255),
    CONSTRAINT pk_knowledge_level_series_aud PRIMARY KEY (rev, id)
);

CREATE TABLE work_task_type_name
(
    id   BIGINT NOT NULL,
    name VARCHAR(255),
    CONSTRAINT pk_work_task_type_name PRIMARY KEY (id)
);

CREATE TABLE work_task_type_name_aud
(
    rev     INTEGER NOT NULL,
    revtype SMALLINT,
    id      BIGINT  NOT NULL,
    name    VARCHAR(255),
    CONSTRAINT pk_work_task_type_name_aud PRIMARY KEY (rev, id)
);

ALTER TABLE work_task_type_aud
    ADD knowledge_domain_id BIGINT;

ALTER TABLE work_task_type_aud
    ADD knowledge_level_id BIGINT;

ALTER TABLE work_task_type
    ADD name BIGINT;

ALTER TABLE knowledge_domain
    ADD short_code VARCHAR(2);

ALTER TABLE knowledge_domain_closure
    ADD CONSTRAINT uc_knowledge_domain_closure UNIQUE (parent_id, child_id);

ALTER TABLE knowledge_domain
    ADD CONSTRAINT uc_knowledge_domain_short_code UNIQUE (short_code);

ALTER TABLE work_task_type
    ADD CONSTRAINT uc_work_task_type_name UNIQUE (name, knowledge_domain_id, knowledge_level_id);

ALTER TABLE knowledge_domain_aud
    ADD CONSTRAINT FK_KNOWLEDGE_DOMAIN_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE knowledge_domain_closure_aud
    ADD CONSTRAINT FK_KNOWLEDGE_DOMAIN_CLOSURE_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE knowledge_domain_closure
    ADD CONSTRAINT FK_KNOWLEDGE_DOMAIN_CLOSURE_ON_CHILD FOREIGN KEY (child_id) REFERENCES knowledge_domain (id);

ALTER TABLE knowledge_domain_closure
    ADD CONSTRAINT FK_KNOWLEDGE_DOMAIN_CLOSURE_ON_PARENT FOREIGN KEY (parent_id) REFERENCES knowledge_domain (id);

ALTER TABLE knowledge_level_aud
    ADD CONSTRAINT FK_KNOWLEDGE_LEVEL_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE organization_aud
    ADD CONSTRAINT FK_ORGANIZATION_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES party_aud (id, rev);

ALTER TABLE person_aud
    ADD CONSTRAINT FK_PERSON_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES party_aud (id, rev);

ALTER TABLE provider_role_aud
    ADD CONSTRAINT FK_PROVIDER_ROLE_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES role_aud (id, rev);

ALTER TABLE knowledge_level_series_aud
    ADD CONSTRAINT FK_knowledge_level_series_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE user_role_aud
    ADD CONSTRAINT FK_USER_ROLE_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES role_aud (id, rev);

ALTER TABLE work_task_aud
    ADD CONSTRAINT FK_WORK_TASK_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES event_reason_aud (id, rev);

ALTER TABLE work_task_type_name_aud
    ADD CONSTRAINT FK_WORK_TASK_TYPE_NAME_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE work_task_type
    ADD CONSTRAINT FK_WORK_TASK_TYPE_ON_NAME FOREIGN KEY (name) REFERENCES work_task_type_name (id);

DROP TABLE work_task_type_closure CASCADE;

DROP TABLE work_task_type_closure_aud CASCADE;

ALTER TABLE knowledge_level_series
    DROP COLUMN knowledge_domain_descriptor;

ALTER TABLE knowledge_domain
    DROP COLUMN service_category_id;

ALTER TABLE work_task_type
    DROP COLUMN short_code;

DROP SEQUENCE work_task_type_closure_seq CASCADE;

ALTER TABLE work_task_type
    ALTER COLUMN knowledge_domain_id SET NOT NULL;

ALTER TABLE work_task_type_aud
    DROP COLUMN name;

ALTER TABLE work_task_type_aud
    ADD name BIGINT;

