create view delivery_allocation_lists as
select string_agg(eda.size::text, ',' ORDER BY size desc, eda.allocation_index) as allocation_list,
       eda.work_project_series_schema_id
from expanded_delivery_allocations eda
group by eda.work_project_series_schema_id;

create view work_project_series_schema_summary as
select wpss.id,
       wttv.task_type_name,
       wttv.knowledge_domain_name,
       wttv.knowledge_level_name,
       dal.allocation_list
from work_project_series_schema wpss
         left outer join work_task_type_view wttv on wttv.id = wpss.work_task_type_id
         left outer join delivery_allocation_lists dal on wpss.id = dal.work_project_series_schema_id;

create view work_schema_node_manual_definitions as
select wsn.name,
       wsn.children_as,
       wsn.dominance_factor,
       wsn.priority,
       wpss.task_type_name,
       wpss.knowledge_domain_name,
       wpss.knowledge_level_name,
       wpss.allocation_list,
       wsn_parent.name as parent_node_name
from work_schema_node wsn
         left outer join work_project_series_schema_summary wpss on wsn.work_project_series_schema_id = wpss.id
         left outer join work_schema_closure wsc on (wsn.id = wsc.child_id and wsc.depth = 1)
         left outer join work_schema_node wsn_parent on wsc.parent_id = wsn_parent.id
where wsn.id not in (select car.work_schema_node_id
                     from carousel car)
  and wsn.id not in (select co.work_schema_node_id from carousel_option co);

create view auto_carousel_group_options as
select cg.name as carousel_group_name,
       wpss.task_type_name,
       wpss.knowledge_domain_name,
       wpss.knowledge_level_name,
       wpss.allocation_list
from carousel_group cg
         join carousel_group_option cgo on cgo.carousel_group_id = cg.work_schema_node_id
         join work_project_series_schema_summary wpss on cgo.work_project_series_schema_id = wpss.id;





