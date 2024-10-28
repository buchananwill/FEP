create view parallel_wps_needed_for_carousel_options as
select coi.assigned_carousel_option_id                   as carousel_option_id,
       coi.work_project_series_schema_id,
       wpss.user_to_provider_ratio                       as breakpoint,
       count(coi)                                        as user_count,
       CEILING(count(coi) / wpss.user_to_provider_ratio) as courses_needed
from carousel_order_item coi
         join work_project_series_schema wpss on coi.work_project_series_schema_id = wpss.id
where coi.active = TRUE
group by wpss.user_to_provider_ratio, coi.work_project_series_schema_id, coi.assigned_carousel_option_id;

create view work_schema_node_leaf_view as
select wsn.work_project_series_schema_id,
       wsn.id                            as work_schema_node_id,
       COALESCE(cnfco.courses_needed, 1) as number_needed
from work_schema_node wsn
         left outer join parallel_wps_needed_for_carousel_options cnfco on wsn.id = cnfco.carousel_option_id
         LEFT JOIN
     carousel_option co ON wsn.id = co.work_schema_node_id
WHERE wsn.work_project_series_schema_id IS NOT NULL
  AND (cnfco.carousel_option_id IS NOT NULL OR co.work_schema_node_id IS NULL);

create view work_schema_node_leaf_allocation_area as
with sum_of_allocations as
         (select sum(size) as allocation_area, rea.work_project_series_schema_id
          from ranked_expanded_allocations rea
          group by rea.work_project_series_schema_id)
select wsnlv.number_needed * soa.allocation_area as total_allocation_area,
       wsnlv.work_schema_node_id,
       wsnlv.work_project_series_schema_id
from work_schema_node_leaf_view wsnlv
         join sum_of_allocations soa on wsnlv.work_project_series_schema_id = soa.work_project_series_schema_id;

create view work_schema_node_roots as
SELECT wsn.id, wsn.priority, wsn.allow_bundle, wsn.name, wsn.prefer_carousel, wsn.dominance_factor, wsn.work_project_series_schema_id
FROM work_schema_node wsn
WHERE wsn.id IN (SELECT wsc.child_id
                 FROM work_schema_closure wsc
                 GROUP BY wsc.child_id
                 HAVING COUNT(wsc.child_id) = 1);

create view work_schema_nodes_in_allocation_tree as
select wsnlaa.*, wsnr.id as root_node_id, wsna.organization_id
from work_schema_node_assignment wsna
         join work_schema_node_roots wsnr on wsnr.id = wsna.work_schema_node_id
         join work_schema_closure wsc on wsnr.id = wsc.parent_id
         join work_schema_node_leaf_allocation_area wsnlaa on wsc.child_id = wsnlaa.work_schema_node_id;

CREATE VIEW task_area_per_work_task_type as
SELECT aggregated_data.task_area, wttv.*
FROM work_task_type_view wttv
         JOIN (SELECT wpss.work_task_type_id, SUM(wsniat.total_allocation_area) AS task_area
               FROM work_schema_nodes_in_allocation_tree wsniat
                        JOIN work_project_series_schema wpss ON wsniat.work_project_series_schema_id = wpss.id
               GROUP BY wpss.work_task_type_id) AS aggregated_data ON wttv.id = aggregated_data.work_task_type_id;

CREATE VIEW task_area_per_knowledge_domain as
select aggregated_data.task_area, kd.*
from knowledge_domain kd
         join (select kd.id, sum(task_area) as task_area
               from task_area_per_work_task_type wttwtaa
                        join work_task_type wtt on wttwtaa.id = wtt.id
                        join knowledge_domain kd on wtt.knowledge_domain_id = kd.id
               group by kd.id) as aggregated_data on kd.id = aggregated_data.id;

CREATE VIEW task_area_per_knowledge_level as
SELECT aggregated_data.task_area, kl.*
FROM knowledge_level kl
         join (select kl.id, sum(task_area) as task_area
               from task_area_per_work_task_type tapwtt
                        join work_task_type wtt on tapwtt.id = wtt.id
                        join knowledge_level kl on kl.id = wtt.knowledge_level_id
               group by kl.id) as aggregated_data on kl.id = aggregated_data.id;
