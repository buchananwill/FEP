create view time_span_start_end_view as
select ts.id, td_start.instant as start_time, td_end.instant as end_time
from time_span ts
         join time_division td_start on ts.start_time_division_id = td_start.id
         join time_division td_end on ts.end_time_division_id = td_end.id
order by td_start.instant;

create view cycle_subspan_start_end_time_view as
select cs.cycle_id, cs.id, cs.zero_indexed_cycle_day, tssev.start_time, tssev.end_time, cs.name
from cycle_subspan cs
         join time_span_start_end_view tssev on cs.time_span_id = tssev.id
order by cs.zero_indexed_cycle_day, tssev.start_time;


CREATE VIEW cycle_subspan_group_view AS
WITH earliest_start_time AS (
    SELECT
        csg.id AS group_id,
        MIN(cssetv.start_time) AS group_start_time,
        MAX(cssetv.end_time) as group_end_time,
        COUNT(csj.id) AS size
    FROM
        cycle_subspan_start_end_time_view cssetv
            JOIN
        cycle_subspan_join csj ON csj.cycle_subspan_id = cssetv.id
            JOIN
        cycle_subspan_group csg ON csj.cycle_subspan_group_id = csg.id
    GROUP BY
        csg.id
)
SELECT
    cssetv.id as cycle_subspan_id,
    cssetv.start_time,
    cssetv.end_time,
    cssetv.zero_indexed_cycle_day,
    cssetv.cycle_id,
    csj.id as cycle_subspan_join_id,
    csg.id as cycle_subspan_group_id,
    est.group_start_time,
    est.group_end_time,
    est.size,
    ROW_NUMBER() OVER (PARTITION BY csg.id ORDER BY cssetv.start_time) AS join_ordinal
FROM
    cycle_subspan_start_end_time_view cssetv
        JOIN
    cycle_subspan_join csj ON csj.cycle_subspan_id = cssetv.id
        JOIN
    cycle_subspan_group csg ON csj.cycle_subspan_group_id = csg.id
        JOIN
    earliest_start_time est ON csg.id = est.group_id
ORDER BY
    cssetv.zero_indexed_cycle_day, est.group_start_time, est.size, cssetv.start_time;

create view cycle_aggregate_view as
select
    cy.*,
    count(distinct cs.id)  as cycle_subspan_count,
    count(distinct csgv.cycle_subspan_group_id) as cycle_subspan_group_count,
    max(csgv.size) as max_cycle_subspan_group_size,
    min(csgv.size) as min_cycle_subspan_group_size,
    ARRAY_AGG(distinct csgv.size order by csgv.size) as cycle_subspan_group_sizes
from cycle cy
         join cycle_subspan_start_end_time_view cs on cy.id = cs.cycle_id
         join cycle_subspan_group_view csgv on cs.id = csgv.cycle_subspan_id
group by cy.id;
