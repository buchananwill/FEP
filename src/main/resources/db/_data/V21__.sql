
CREATE TABLE cost_parameter_aud
(
    rev         INTEGER NOT NULL,
    revtype     SMALLINT,
    id          BIGINT  NOT NULL,
    name        VARCHAR(255),
    schedule_id BIGINT,
    position    INTEGER,
    CONSTRAINT pk_cost_parameter_aud PRIMARY KEY (rev, id)
);

ALTER TABLE cost_parameter_aud
    ADD CONSTRAINT FK_COST_PARAMETER_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);
