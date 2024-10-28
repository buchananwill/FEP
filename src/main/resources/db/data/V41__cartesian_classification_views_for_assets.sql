CREATE VIEW relevant_asset_role_suitabilities AS
SELECT
    rri.work_task_type_id,
    rri.id AS resource_requirement_item_id,
    rri.asset_role_type_id,
    rt_wtt_s.asset_id
FROM
    resource_requirement_item rri
        JOIN
    asset_role_work_task_suitability rt_wtt_s
    ON rri.asset_role_type_id = rt_wtt_s.asset_role_type_id
        AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
WHERE
    rt_wtt_s.rating > 0;

CREATE VIEW individual_classifications_on_asset_role_suitability AS
SELECT
    rri.work_task_type_id,
    rri.id as resource_requirement_item_id,
    rri.asset_role_type_id,
    COALESCE(STRING_AGG(rt_wtt_s.asset_id::text, ',' ORDER BY rri.asset_role_type_id), 'NULL') AS asset_subset,
    DENSE_RANK() OVER (ORDER BY COALESCE(STRING_AGG(rt_wtt_s.asset_id::text, ',' ORDER BY rt_wtt_s.asset_id), 'NULL')) AS classification_set_id,
    COUNT(DISTINCT rt_wtt_s.asset_id) as available_asset_count
FROM
    resource_requirement_item rri
        LEFT JOIN
    asset_role_work_task_suitability rt_wtt_s
    ON rri.asset_role_type_id = rt_wtt_s.asset_role_type_id
        AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
        AND rt_wtt_s.rating > 0
WHERE rri.asset_role_type_id is not null
GROUP BY
    rri.work_task_type_id,
    rri.id;

CREATE VIEW combined_classifications_on_asset_role_suitability AS
SELECT
    work_task_type_id,
    COUNT(resource_requirement_item_id) AS num_inner_sets,  -- Count the number of inner lists
    STRING_AGG(asset_subset, ';' ORDER BY asset_role_type_id) AS classification_list
FROM
    individual_classifications_on_asset_role_suitability
GROUP BY
    work_task_type_id;

CREATE VIEW classification_with_available_assets_count AS
SELECT
    cc.work_task_type_id,
    cc.classification_list,
    cc.num_inner_sets,
    COUNT(DISTINCT rs.asset_id) AS available_assets,
    DENSE_RANK() OVER (ORDER BY cc.classification_list) AS classification_set_id
FROM
    combined_classifications_on_asset_role_suitability cc
        JOIN
    relevant_asset_role_suitabilities rs
    ON rs.work_task_type_id = cc.work_task_type_id
GROUP BY
    cc.work_task_type_id, cc.classification_list, cc.num_inner_sets;

