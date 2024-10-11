create view cycle_subspan_group_size_count as
select size, count(distinct cycle_subspan_group_id), csgv.cycle_id
from cycle_subspan_group_view csgv
group by csgv.size, csgv.cycle_id;

create view work_schema_node_allocation_rollup_feasibility_csg_sizes as
select wsn.name,
       wsnraa.*,
       (csgsc.count - wsnraa.rank_size_count) as residual_csg_count,
       csgsc.cycle_id
from work_schema_node_rollup_aggregated_allocations wsnraa
         join cycle_subspan_group_size_count csgsc on csgsc.size = wsnraa.rank_size
         join work_schema_node wsn on wsn.id = wsnraa.root_node_id;

create view work_schema_node_allocation_rollup_feasibility_total as
select wsnt.*,
       (cav.cycle_subspan_count - wsnt.delivery_allocation_sum) as residual_cycle_subspan_count,
       cav.id                                                   as cycle_id
from work_schema_node_root_total_delivery_allocation_rollup wsnt
         cross join cycle_aggregate_view cav;