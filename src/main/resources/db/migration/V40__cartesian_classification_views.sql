CREATE VIEW work_task_type_to_party_cartesian_classification AS
WITH individual_classifications AS (SELECT rri.work_task_type_id,
                                           rri.id                                                              AS resource_requirement_item_id,
                                           rri.provider_role_type_id as provider_role_type_id,
                                           STRING_AGG(rt_wtt_s.party_id::text, ',' ORDER BY rt_wtt_s.party_id) AS party_subset
                                    FROM resource_requirement_item rri
                                             JOIN
                                         provider_role_type rt ON rri.provider_role_type_id = rt.id
                                             JOIN
                                         provider_role_type_work_task_type_suitability rt_wtt_s
                                         ON rt.id = rt_wtt_s.provider_role_type_id
                                             AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
                                             JOIN
                                         party r ON r.id = rt_wtt_s.party_id
                                    WHERE rt_wtt_s.rating > 0
                                    GROUP BY rri.work_task_type_id,
                                             rri.id),
     final_classification AS (SELECT work_task_type_id,
                                     COUNT(resource_requirement_item_id)                                 AS num_inner_sets, -- Count the number of inner lists
                                     STRING_AGG(party_subset, ';' ORDER BY provider_role_type_id) AS classification_list
                              FROM individual_classifications
                              GROUP BY work_task_type_id),
     cartesian_classification AS (SELECT work_task_type_id                                AS work_task_type_id,
                                         classification_list,
                                         num_inner_sets, -- Display the count of inner lists
                                         DENSE_RANK() OVER (ORDER BY classification_list) AS classification_set_id
                                  FROM final_classification
                                  ORDER BY work_task_type_id)
select cc.work_task_type_id,
       cc.classification_list,
       cc.num_inner_sets,
       COUNT(distinct prtwtts.party_id) as available_parties,
       cc.classification_set_id
from cartesian_classification cc
         join provider_role_type_work_task_type_suitability prtwtts
              on prtwtts.work_task_type_id = cc.work_task_type_id
where prtwtts.rating > 0
group by cc.work_task_type_id, cc.classification_list, cc.num_inner_sets, classification_set_id;

CREATE VIEW work_task_type_to_asset_cartesian_classification AS
WITH individual_classifications AS (SELECT rri.work_task_type_id,
                                           rri.id                                                              AS resource_requirement_item_id,
                                           rri.asset_role_type_id as asset_role_type_id,
                                           STRING_AGG(rt_wtt_s.asset_id::text, ',' ORDER BY rt_wtt_s.asset_id) AS asset_subset
                                    FROM resource_requirement_item rri
                                             JOIN
                                         asset_role_type rt ON rri.asset_role_type_id = rt.id
                                             JOIN
                                         asset_role_work_task_suitability rt_wtt_s
                                         ON rt.id = rt_wtt_s.asset_role_type_id
                                             AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
                                             JOIN
                                         asset r ON r.id = rt_wtt_s.asset_id
                                    WHERE rt_wtt_s.rating > 0
                                    GROUP BY rri.work_task_type_id,
                                             rri.id),
     final_classification AS (SELECT work_task_type_id,
                                     COUNT(resource_requirement_item_id)                                 AS num_inner_sets, -- Count the number of inner lists
                                     STRING_AGG(asset_subset, ';' ORDER BY asset_role_type_id) AS classification_list
                              FROM individual_classifications
                              GROUP BY work_task_type_id),
     cartesian_classification AS (SELECT work_task_type_id                                AS work_task_type_id,
                                         classification_list,
                                         num_inner_sets, -- Display the count of inner lists
                                         DENSE_RANK() OVER (ORDER BY classification_list) AS classification_set_id
                                  FROM final_classification
                                  ORDER BY work_task_type_id)
select cc.work_task_type_id,
       cc.classification_list,
       cc.num_inner_sets,
       COUNT(distinct arwtts.asset_id) as available_assets,
       cc.classification_set_id
from cartesian_classification cc
         join asset_role_work_task_suitability arwtts
              on arwtts.work_task_type_id = cc.work_task_type_id
where arwtts.rating > 0
group by cc.work_task_type_id, cc.classification_list, cc.num_inner_sets, classification_set_id;