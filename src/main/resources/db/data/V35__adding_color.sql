CREATE SEQUENCE IF NOT EXISTS color_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE color
(
    id    BIGINT   NOT NULL,
    name  VARCHAR(63),
    red   SMALLINT NOT NULL,
    green SMALLINT NOT NULL,
    blue  SMALLINT NOT NULL,
    alpha FLOAT    NOT NULL,
    CONSTRAINT pk_color PRIMARY KEY (id)
);

CREATE TABLE color_aud
(
    rev     INTEGER  NOT NULL,
    revtype SMALLINT,
    id      BIGINT   NOT NULL,
    name    VARCHAR(63),
    red     SMALLINT NOT NULL,
    green   SMALLINT NOT NULL,
    blue    SMALLINT NOT NULL,
    alpha   FLOAT    NOT NULL,
    CONSTRAINT pk_color_aud PRIMARY KEY (rev, id)
);

ALTER TABLE color_aud
    ADD CONSTRAINT FK_COLOR_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);
