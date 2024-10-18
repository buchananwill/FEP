ALTER TABLE color
    DROP COLUMN alpha;

ALTER TABLE color
    ADD alpha SMALLINT NOT NULL;

ALTER TABLE color_aud
    DROP COLUMN alpha;

ALTER TABLE color_aud
    ADD alpha SMALLINT NOT NULL;
