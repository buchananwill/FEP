-- FIND ALL THE WORK PROJECT SERIES THAT ARE ASSIGNED DIRECTLY OR INDIRECTLY TO AN ORGANIZATION
CREATE VIEW organization_work_project_series_roll_down as
SELECT oliv.organization_id,
       wps.source_node_id AS source_work_schema_node,
       wps.id,
       org_rel.parent_id   AS source_organization,
       wps.schedule_id,
       wps.work_schema,
       wps.work_type_id
FROM organization_leaf_id_view oliv
         JOIN organization_relationship org_rel ON org_rel.child_id = oliv.organization_id
         JOIN work_project_series wps ON wps.organization_id = org_rel.parent_id;
