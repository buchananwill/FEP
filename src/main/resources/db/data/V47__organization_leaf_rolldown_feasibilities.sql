create view organization_leaf_id_view as
with parent_counts as (select org_rel.parent_id, count(org_rel.parent_id) as parent_count
                       from organization_relationship org_rel
                       group by org_rel.parent_id)
select parent_counts.parent_id as organization_id
from parent_counts
where parent_counts.parent_count = 1;

create view organization_leaf_assignment_inheritance as
select o_leaf.organization_id, wsna.work_schema_node_id
from organization_leaf_id_view o_leaf
         join organization_relationship org_rel on org_rel.child_id = o_leaf.organization_id
         join work_schema_node_assignment wsna on wsna.organization_id = org_rel.parent_id;

create view organization_leaf_allocation_inheritance as
select olai.organization_id,
       wsnraa.rank_size,
       sum(wsnraa.rank_size_count) as rank_size_inherited_allocation
from organization_leaf_assignment_inheritance olai
         join work_schema_node_rollup_aggregated_allocations wsnraa on wsnraa.root_node_id = olai.work_schema_node_id
group by olai.organization_id, wsnraa.rank_size;

create view organization_leaf_cycle_subspan_group_feasibility as
select olai.*,
       (csgsc.count - olai.rank_size_inherited_allocation) as residual_cycle_subspan_groups_per_size,
       csgsc.cycle_id
from organization_leaf_allocation_inheritance olai
         join cycle_subspan_group_size_count csgsc on csgsc.size = olai.rank_size;

create view organization_leaf_total_allocation_per_csg_size as
select olai.organization_id,
       olai.rank_size,
       (olai.rank_size_inherited_allocation * rank_size) as total_inherited_allocation
from organization_leaf_allocation_inheritance olai;

create view organization_leaf_total_allocation_feasibility as
select
    oltapcs.organization_id,
    sum(oltapcs.total_inherited_allocation) as total_allocation_all_sizes,
    cav.cycle_subspan_count - sum(oltapcs.total_inherited_allocation) as residual_cycle_subspan_count,
    cav.id as cycle_id
from organization_leaf_total_allocation_per_csg_size oltapcs
         cross join cycle_aggregate_view cav
group by oltapcs.organization_id ,cav.id, cav.cycle_subspan_count