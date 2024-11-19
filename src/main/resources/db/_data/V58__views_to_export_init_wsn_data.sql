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
SELECT wsn.name,
       CASE
           WHEN wsn.id IN (SELECT car.work_schema_node_id FROM carousel car)
               THEN 'CAROUSEL'
           ELSE wsn.children_as
        END AS children_as,
       wsn.dominance_factor,
       wsn.priority,
       wpss.task_type_name,
       wpss.knowledge_domain_name,
       wpss.knowledge_level_name,
       wpss.allocation_list,
       wsn_parent.name AS parent_node_name,
       CASE
           WHEN wsn.id IN (SELECT car.work_schema_node_id FROM carousel car)
               THEN 'CAROUSEL'
           WHEN wsn.id IN (SELECT cg.work_schema_node_id FROM carousel_group cg)
               THEN 'CAROUSEL_GROUP'
           ELSE 'NONE'
           END AS auto
FROM work_schema_node wsn
         LEFT OUTER JOIN work_project_series_schema_summary wpss ON wsn.work_project_series_schema_id = wpss.id
         LEFT OUTER JOIN work_schema_closure wsc ON (wsn.id = wsc.child_id AND wsc.depth = 1)
         LEFT OUTER JOIN work_schema_node wsn_parent ON wsc.parent_id = wsn_parent.id
WHERE wsn.id NOT IN (SELECT co.work_schema_node_id FROM carousel_option co);

create view auto_carousel_group_options as
select cg.name as carousel_group_name,
       wpss.task_type_name,
       wpss.knowledge_domain_name,
       wpss.knowledge_level_name,
       wpss.allocation_list
from carousel_group cg
         join carousel_group_option cgo on cgo.carousel_group_id = cg.work_schema_node_id
         join work_project_series_schema_summary wpss on cgo.work_project_series_schema_id = wpss.id;





