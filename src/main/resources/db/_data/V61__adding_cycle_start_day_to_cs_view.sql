create or replace view cycle_subspan_start_end_time_view(cycle_id, id, zero_indexed_cycle_day, start_time, end_time, name) as
SELECT cs.cycle_id,
       cs.id,
       cs.zero_indexed_cycle_day,
       tssev.start_time,
       tssev.end_time,
       cs.name,
       cycle.cycle_day_zero
FROM cycle_subspan cs
         JOIN time_span_start_end_view tssev ON cs.time_span_id = tssev.id
         join cycle on cs.cycle_id = cycle.id
ORDER BY cs.zero_indexed_cycle_day, tssev.start_time;