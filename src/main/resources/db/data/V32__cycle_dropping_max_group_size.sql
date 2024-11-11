
ALTER TABLE cycle
    DROP COLUMN max_group_size;

ALTER TABLE cycle_aud
    DROP COLUMN max_group_size;

ALTER table cycle_subspan_group
    DROP COLUMN size;

ALTER table cycle_subspan_group_aud
    DROP COLUMN size;

ALTER TABLE cycle_subspan_join
    DROP COLUMN join_ordinal;

ALTER TABLE cycle_subspan_join_aud
    DROP COLUMN join_ordinal;
