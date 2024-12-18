-- FIND ALL THE WORK PROJECT SERIES THAT ARE ASSIGNED DIRECTLY OR INDIRECTLY TO AN ORGANIZATION
CREATE VIEW organization_work_project_series_roll_down as
SELECT oliv.organization_id,
       wpsa.source_node_id AS source_work_schema_node,
       wpsa.work_project_series_id,
       org_rel.parent_id   AS source_organization,
       wps.schedule_id,
       wps.work_project_series_schema,
       wps.work_task_type_id
FROM organization_leaf_id_view oliv
         JOIN organization_relationship org_rel ON org_rel.child_id = oliv.organization_id
         JOIN work_project_series_assignment wpsa ON wpsa.organization_id = org_rel.parent_id
         JOIN work_project_series wps ON wpsa.work_project_series_id = wps.id;