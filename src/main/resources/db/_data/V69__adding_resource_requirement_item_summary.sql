CREATE VIEW resource_requirement_item_summary AS
SELECT
    rri.id,
    wttv.task_type_name,
    wttv.knowledge_domain_name,
    wttv.knowledge_level_name,
    prt.name as provider_role_type_name,
    art.name as asset_role_type_name
FROM work_task_type_view wttv
         LEFT OUTER JOIN resource_requirement_item rri ON wttv.id = rri.work_task_type_id
         LEFT OUTER JOIN asset_role_type art ON rri.asset_role_type_id = art.id
         LEFT OUTER JOIN provider_role_type prt ON prt.id = rri.provider_role_type_id
