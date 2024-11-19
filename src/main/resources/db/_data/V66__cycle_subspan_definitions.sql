CREATE VIEW cycle_subspan_definitions AS
SELECT csset.start_time,
       csset.end_time,
       STRING_AGG(csgv.size::TEXT, ',' ORDER BY csgv.size) as begins_groups_of_size,
       csset.zero_indexed_cycle_day,
       csset.name
FROM cycle_subspan_start_end_time_view csset
         LEFT OUTER JOIN cycle_subspan_group_view csgv ON csset.id = csgv.cycle_subspan_id AND csgv.join_ordinal = 1
GROUP BY csset.start_time, csset.end_time, cycle_subspan_id, csset.zero_indexed_cycle_day, csset.name
ORDER BY zero_indexed_cycle_day, csset.start_time;