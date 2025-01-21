CREATE VIEW cycle_subspans_with_index_and_day_ordinal AS
WITH cycle_subspans_in_cycle_ranking AS (SELECT id,
                                                RANK()
                                                OVER (PARTITION BY cycle_id ORDER BY zero_indexed_cycle_day, start_time) AS cycle_subspan_index
                                         FROM cycle_subspan_start_end_time_view)
SELECT cycle_id,
       cssetv.id,
       zero_indexed_cycle_day,
       start_time,
       end_time,
       name,
       cycle_day_zero,
       RANK() OVER (PARTITION BY cycle_id, zero_indexed_cycle_day ORDER BY csicr.cycle_subspan_index) AS day_ordinal,
       csicr.cycle_subspan_index
FROM cycle_subspan_start_end_time_view cssetv
         JOIN cycle_subspans_in_cycle_ranking csicr ON cssetv.id = csicr.id;