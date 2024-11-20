create or replace view org_example.cycle_subspan_definitions
            (start_time, end_time, begins_groups_of_size, zero_indexed_cycle_day, name) as
SELECT csset.start_time,
       csset.end_time,
       STRING_AGG(csgv.size::TEXT, ','::TEXT ORDER BY csgv.size) AS begins_groups_of_size,
       csset.zero_indexed_cycle_day,
       csset.name,
       csgv.cycle_id
FROM org_example.cycle_subspan_start_end_time_view csset
         LEFT JOIN org_example.cycle_subspan_group_view csgv
                   ON csset.id = csgv.cycle_subspan_id AND csgv.join_ordinal = 1
GROUP BY csset.start_time, csset.end_time, csgv.cycle_subspan_id, csset.zero_indexed_cycle_day, csset.name, csgv.cycle_id
ORDER BY csset.zero_indexed_cycle_day, csset.start_time;

