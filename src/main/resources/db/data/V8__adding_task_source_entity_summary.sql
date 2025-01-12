CREATE VIEW task_source_entity_summary AS
(
SELECT task_source_entity.id,
       o.name                    AS organization_name,
       wsn.name                  AS work_schema_node_name,
       wss.knowledge_domain_name AS knowledge_domain_name,
       wss.knowledge_level_name  AS knowledge_level_name,
       wss.work_type_category    AS work_type_category,
       task_source_entity.schedule_id,
       tse_parent.id             AS parent_id
FROM task_source_entity
         JOIN org_some_data.organization o ON o.id = task_source_entity.organization_id
         JOIN org_some_data.work_schema_node wsn ON wsn.id = task_source_entity.work_schema_node_id
         LEFT OUTER JOIN work_schema_summary wss ON wsn.work_schema_id = wss.id
         LEFT OUTER JOIN task_source_closure tsc ON task_source_entity.id = tsc.child_id AND tsc.depth = 1
         LEFT OUTER JOIN task_source_entity tse_parent ON tsc.parent_id = tse_parent.id
    );