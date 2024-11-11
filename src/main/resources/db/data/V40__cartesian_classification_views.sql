CREATE VIEW relevant_provider_role_suitabilities AS
SELECT
    rri.work_task_type_id,
    rri.id AS resource_requirement_item_id,
    rri.provider_role_type_id,
    rt_wtt_s.party_id
FROM
    resource_requirement_item rri
        JOIN
    provider_role_type_work_task_type_suitability rt_wtt_s
    ON rri.provider_role_type_id = rt_wtt_s.provider_role_type_id
        AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
WHERE
    rt_wtt_s.rating > 0;


CREATE VIEW individual_classifications_on_provider_role_suitability AS
SELECT
    rri.work_task_type_id,
    rri.id AS resource_requirement_item_id,
    rri.provider_role_type_id,
    COALESCE(STRING_AGG(rt_wtt_s.party_id::text, ',' ORDER BY rt_wtt_s.party_id), 'NULL') AS party_subset,
    DENSE_RANK() OVER (ORDER BY COALESCE(STRING_AGG(rt_wtt_s.party_id::text, ',' ORDER BY rt_wtt_s.party_id), 'NULL')) AS classification_set_id,
    COUNT(DISTINCT rt_wtt_s.party_id) as available_party_count
FROM
    resource_requirement_item rri
        LEFT JOIN
    provider_role_type_work_task_type_suitability rt_wtt_s
    ON rri.provider_role_type_id = rt_wtt_s.provider_role_type_id
        AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
        AND rt_wtt_s.rating > 0
WHERE rri.provider_role_type_id is not null
GROUP BY
    rri.work_task_type_id,
    rri.id;


CREATE VIEW combined_classifications_on_provider_role_suitability AS
SELECT
    work_task_type_id,
    COUNT(resource_requirement_item_id) AS num_inner_sets,  -- Count the number of inner lists
    STRING_AGG(party_subset, ';' ORDER BY provider_role_type_id) AS classification_list
FROM
    individual_classifications_on_provider_role_suitability
GROUP BY
    work_task_type_id;

CREATE VIEW classification_with_available_parties_count AS
SELECT
    cc.work_task_type_id,
    cc.classification_list,
    cc.num_inner_sets,
    COUNT(DISTINCT rs.party_id) AS available_parties,
    DENSE_RANK() OVER (ORDER BY cc.classification_list) AS classification_set_id
FROM
    combined_classifications_on_provider_role_suitability cc
        JOIN
    relevant_provider_role_suitabilities rs
    ON rs.work_task_type_id = cc.work_task_type_id
GROUP BY
    cc.work_task_type_id, cc.classification_list, cc.num_inner_sets;

