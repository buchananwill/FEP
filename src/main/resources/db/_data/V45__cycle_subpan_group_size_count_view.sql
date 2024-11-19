create or replace view cycle_subspan_group_size_count as
select size, count(distinct cycle_subspan_group_id), csgv.cycle_id
from cycle_subspan_group_view csgv
group by csgv.size, csgv.cycle_id;