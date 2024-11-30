DROP VIEW if exists work_task_type_area_index;

CREATE VIEW
    asset_aggregated_data AS
(
SELECT cc.classification_list  AS asset_classification_list,
       SUM(tapwtt_1.task_area) AS asset_classification_total_task_area
FROM combined_classifications_on_asset_role_suitability cc
         LEFT JOIN task_area_per_work_task_type tapwtt_1
                   ON tapwtt_1.id = cc.work_task_type_id
GROUP BY cc.classification_list);

CREATE VIEW
    available_assets AS
(
SELECT cc.classification_list,
       COUNT(DISTINCT rs_1.asset_id) AS total_assets_available
FROM combined_classifications_on_asset_role_suitability cc
         JOIN relevant_asset_role_suitabilities rs_1
              ON rs_1.work_task_type_id = cc.work_task_type_id
GROUP BY cc.classification_list
    );

CREATE VIEW
    provider_aggregated_data AS
(
SELECT cc.classification_list  AS provider_classification_list,
       SUM(tapwtt_1.task_area) AS provider_classification_total_task_area
FROM combined_classifications_on_provider_role_suitability cc
         LEFT JOIN task_area_per_work_task_type tapwtt_1
                   ON tapwtt_1.id = cc.work_task_type_id
GROUP BY cc.classification_list
    );

CREATE VIEW
    available_providers AS
(
SELECT cc.classification_list,
       COUNT(DISTINCT rs_1.party_id) AS total
FROM combined_classifications_on_provider_role_suitability cc
         JOIN relevant_provider_role_suitabilities rs_1
              ON rs_1.work_task_type_id = cc.work_task_type_id
GROUP BY cc.classification_list);

CREATE VIEW providers_max_theoretical_bandwidth AS
(
SELECT cc.classification_list,
       ap.total                     AS providers_total,
       cc.num_inner_sets,
       ap.total / cc.num_inner_sets AS theoretical_provider_bandwidth
FROM combined_classifications_on_provider_role_suitability cc
         JOIN available_providers ap ON ap.classification_list = cc.classification_list
    );
CREATE VIEW assets_max_theoretical_bandwidth AS
(
SELECT cc.classification_list,
       aa.total_assets_available                     AS assets_total,
       cc.num_inner_sets,
       aa.total_assets_available / cc.num_inner_sets AS theoretical_asset_bandwidth
FROM combined_classifications_on_asset_role_suitability cc
         JOIN available_assets aa ON aa.classification_list = cc.classification_list
    );

CREATE VIEW asset_classification_ranking_criteria AS
SELECT cc_o_ars.work_task_type_id,
       cc_o_ars.classification_list,
       amtb.assets_total,
       amtb.num_inner_sets                                                           AS asset_roles_required_per_task,
       asset_classification_total_task_area,
       amtb.theoretical_asset_bandwidth,
       a_agg.asset_classification_total_task_area / amtb.theoretical_asset_bandwidth AS area_over_bandwidth
FROM combined_classifications_on_asset_role_suitability cc_o_ars
         JOIN asset_aggregated_data a_agg ON a_agg.asset_classification_list = cc_o_ars.classification_list
         JOIN assets_max_theoretical_bandwidth amtb ON cc_o_ars.classification_list = amtb.classification_list
GROUP BY cc_o_ars.classification_list, asset_classification_total_task_area, amtb.theoretical_asset_bandwidth,
         cc_o_ars.work_task_type_id, amtb.assets_total, amtb.num_inner_sets;

CREATE VIEW provider_classification_ranking_criteria AS
SELECT cc_o_prs.work_task_type_id,
       cc_o_prs.classification_list,
       pmtb.providers_total,
       pmtb.num_inner_sets                                                                 AS provider_roles_required_per_task,
       provider_classification_total_task_area,
       pmtb.theoretical_provider_bandwidth,
       p_agg.provider_classification_total_task_area / pmtb.theoretical_provider_bandwidth AS area_over_bandwidth
FROM combined_classifications_on_provider_role_suitability cc_o_prs
         JOIN provider_aggregated_data p_agg ON p_agg.provider_classification_list = cc_o_prs.classification_list
         JOIN providers_max_theoretical_bandwidth pmtb ON cc_o_prs.classification_list = pmtb.classification_list
GROUP BY cc_o_prs.classification_list, provider_classification_total_task_area, pmtb.theoretical_provider_bandwidth,
         cc_o_prs.work_task_type_id, pmtb.providers_total, pmtb.num_inner_sets;



CREATE VIEW work_task_type_ranking_criteria AS
SELECT tapwtt.id,
       tapwtt.knowledge_domain_name,
       tapwtt.knowledge_level_name,
       tapwtt.task_type_name,
       tapwtt.task_area,
       ac_rc.asset_classification_total_task_area,
       ac_rc.assets_total,
       ac_rc.asset_roles_required_per_task,
       ac_rc.theoretical_asset_bandwidth,
       ac_rc.area_over_bandwidth AS assets_task_area_over_bandwidth,
       pc_rc.provider_classification_total_task_area,
       pc_rc.providers_total,
       pc_rc.provider_roles_required_per_task,
       pc_rc.theoretical_provider_bandwidth,
       pc_rc.area_over_bandwidth AS providers_task_area_over_bandwidth
FROM task_area_per_work_task_type tapwtt
         JOIN provider_classification_ranking_criteria pc_rc ON pc_rc.work_task_type_id = tapwtt.id
         JOIN asset_classification_ranking_criteria ac_rc ON ac_rc.work_task_type_id = tapwtt.id;


CREATE VIEW work_task_type_classification_ranks AS
SELECT wttrc.id,
       DENSE_RANK()
       OVER (ORDER BY (wttrc.asset_roles_required_per_task) DESC, wttrc.assets_task_area_over_bandwidth DESC, asset_classification_total_task_area DESC)::INTEGER          AS asset_classification_rank,
       DENSE_RANK()
       OVER (ORDER BY (wttrc.provider_roles_required_per_task) DESC, wttrc.providers_task_area_over_bandwidth DESC, provider_classification_total_task_area DESC)::INTEGER AS provider_classification_rank,
       wttrc.provider_roles_required_per_task,
       wttrc.asset_roles_required_per_task
FROM work_task_type_ranking_criteria wttrc;

CREATE VIEW work_task_type_task_area_rank AS
SELECT tapwtt.id,
       tapwtt.task_type_name,
       tapwtt.knowledge_domain_name,
       tapwtt.knowledge_level_name,
       tapwtt.task_area,
       DENSE_RANK() OVER (ORDER BY LEAST(wtt_ranks.asset_classification_rank, wtt_ranks.provider_classification_rank), GREATEST(
               wtt_ranks.asset_classification_rank,
               wtt_ranks.provider_classification_rank), tapwtt.task_area DESC ,tapwtt.id)::INTEGER AS work_task_type_rank,
       wtt_ranks.asset_classification_rank,
       wtt_ranks.provider_classification_rank,
       wtt_ranks.asset_roles_required_per_task,
       wtt_ranks.provider_roles_required_per_task
FROM task_area_per_work_task_type tapwtt
         JOIN work_task_type_classification_ranks wtt_ranks ON wtt_ranks.id = tapwtt.id
