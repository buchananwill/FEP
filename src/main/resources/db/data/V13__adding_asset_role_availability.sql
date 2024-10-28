ALTER TABLE role_availability
    DROP CONSTRAINT fk8v7vx9mu1nu99en04ikb457mr;

ALTER TABLE role_availability
    DROP CONSTRAINT fkh5qf0pciu1s2xm61dpbrqjpe2;

ALTER TABLE role_availability_aud
    DROP CONSTRAINT fkk502yhtxvp8qxq00kx16y881g;

ALTER TABLE role_availability
    DROP CONSTRAINT fktj8nswtl5a9vuy8j0nojmnkve;

CREATE SEQUENCE IF NOT EXISTS asset_role_availability_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS provider_role_availability_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE asset_role_availability
(
    id                BIGINT NOT NULL,
    asset_role_id     BIGINT NOT NULL,
    asset_id          BIGINT NOT NULL,
    cycle_subspan_id  BIGINT NOT NULL,
    availability_code SMALLINT,
    CONSTRAINT pk_asset_role_availability PRIMARY KEY (id)
);

CREATE TABLE asset_role_availability_aud
(
    rev               INTEGER NOT NULL,
    revtype           SMALLINT,
    id                BIGINT  NOT NULL,
    asset_role_id     BIGINT,
    asset_id          BIGINT,
    cycle_subspan_id  BIGINT,
    availability_code SMALLINT,
    CONSTRAINT pk_asset_role_availability_aud PRIMARY KEY (rev, id)
);

CREATE TABLE provider_role_availability
(
    id                     BIGINT NOT NULL,
    provider_party_role_id BIGINT NOT NULL,
    party_id               BIGINT NOT NULL,
    cycle_subspan_id       BIGINT NOT NULL,
    availability_code      SMALLINT,
    CONSTRAINT pk_provider_role_availability PRIMARY KEY (id)
);

CREATE TABLE provider_role_availability_aud
(
    rev                    INTEGER NOT NULL,
    revtype                SMALLINT,
    id                     BIGINT  NOT NULL,
    provider_party_role_id BIGINT,
    party_id               BIGINT,
    cycle_subspan_id       BIGINT,
    availability_code      SMALLINT,
    CONSTRAINT pk_provider_role_availability_aud PRIMARY KEY (rev, id)
);

ALTER TABLE asset_role_availability
    ADD CONSTRAINT uc_asset_role_availability UNIQUE (asset_id, cycle_subspan_id);

ALTER TABLE provider_role_availability
    ADD CONSTRAINT uc_provider_role_availability UNIQUE (party_id, cycle_subspan_id);

ALTER TABLE asset_role_availability_aud
    ADD CONSTRAINT FK_ASSET_ROLE_AVAILABILITY_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE asset_role_availability
    ADD CONSTRAINT FK_ASSET_ROLE_AVAILABILITY_ON_ASSET FOREIGN KEY (asset_id) REFERENCES asset (id);

ALTER TABLE asset_role_availability
    ADD CONSTRAINT FK_ASSET_ROLE_AVAILABILITY_ON_ASSET_ROLE FOREIGN KEY (asset_role_id) REFERENCES asset_role (id);

ALTER TABLE asset_role_availability
    ADD CONSTRAINT FK_ASSET_ROLE_AVAILABILITY_ON_CYCLE_SUBSPAN FOREIGN KEY (cycle_subspan_id) REFERENCES cycle_subspan (id);

ALTER TABLE provider_role_availability_aud
    ADD CONSTRAINT FK_PROVIDER_ROLE_AVAILABILITY_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE provider_role_availability
    ADD CONSTRAINT FK_PROVIDER_ROLE_AVAILABILITY_ON_CYCLE_SUBSPAN FOREIGN KEY (cycle_subspan_id) REFERENCES cycle_subspan (id);

ALTER TABLE provider_role_availability
    ADD CONSTRAINT FK_PROVIDER_ROLE_AVAILABILITY_ON_PARTY FOREIGN KEY (party_id) REFERENCES party (id);

ALTER TABLE provider_role_availability
    ADD CONSTRAINT FK_PROVIDER_ROLE_AVAILABILITY_ON_PROVIDER_PARTY_ROLE FOREIGN KEY (provider_party_role_id) REFERENCES provider_role (id);

DROP TABLE role_availability CASCADE;

DROP TABLE role_availability_aud CASCADE;

DROP SEQUENCE role_availability_seq CASCADE;

ALTER TABLE work_task_type
    ALTER COLUMN name SET NOT NULL;
