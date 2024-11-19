CREATE SEQUENCE IF NOT EXISTS cost_parameter_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE cost_parameter
(
    id          BIGINT  NOT NULL,
    name        VARCHAR(255),
    schedule_id BIGINT  NOT NULL,
    position    INTEGER NOT NULL,
    CONSTRAINT pk_cost_parameter PRIMARY KEY (id)
);

ALTER TABLE cost_parameter
    ADD CONSTRAINT uc_cost_parameter_name UNIQUE (name, schedule_id);

ALTER TABLE cost_parameter
    ADD CONSTRAINT uc_costparameter_schedule_id UNIQUE (schedule_id, position);

ALTER TABLE cost_parameter
    ADD CONSTRAINT FK_COST_PARAMETER_ON_SCHEDULE FOREIGN KEY (schedule_id) REFERENCES schedule (id);

