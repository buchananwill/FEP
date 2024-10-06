ALTER TABLE cycle
    ADD nominal_cycle_subspan_length_in_minutes SMALLINT;

ALTER TABLE cycle
    ALTER COLUMN nominal_cycle_subspan_length_in_minutes SET NOT NULL;

ALTER TABLE cycle_aud
    ADD nominal_cycle_subspan_length_in_minutes SMALLINT;
