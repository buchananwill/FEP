ALTER TABLE person_name
    ADD COLUMN person_id bigint NOT NULL REFERENCES person(id),
    ADD COLUMN name_ordinal int NOT NULL,
    ADD CONSTRAINT name_ordinal_unique_per_person UNIQUE (name_ordinal, person_id);

CREATE INDEX person_name_value_index ON person_name(value);

ALTER TABLE person_name_aud
    ADD COLUMN person_id bigint NOT NULL,
    ADD COLUMN name_ordinal int NOT NULL;

DROP TABLE person_name_join CASCADE;
DROP TABLE person_name_join_aud CASCADE;
