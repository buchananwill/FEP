CREATE VIEW organization_work_plan AS
-- All organizations with work
WITH organizations_with_work AS (SELECT org.id, wsna.work_schema_node_id
                                 FROM organization org
                                          JOIN work_schema_node_assignment wsna
                                               ON org.id = wsna.organization_id AND wsna.work_schema_node_id IS NOT NULL)
-- All descendants of organizations with work (including self)
SELECT org.name, org.id, oww.work_schema_node_id, org.type_id
FROM organization org
         JOIN organization_relationship org_rel ON org.id = org_rel.child_id
         RIGHT JOIN organizations_with_work org_parent_has_work ON org_rel.parent_id = org_parent_has_work.id
         LEFT OUTER JOIN organizations_with_work oww on org.id = oww.id
GROUP BY org.name, org.id, oww.work_schema_node_id, org.type_id