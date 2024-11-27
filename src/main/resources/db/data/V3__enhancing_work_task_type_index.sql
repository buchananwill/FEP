DROP VIEW if exists work_task_type_area_index;

CREATE VIEW work_task_type_roles_required_counts AS
SELECT wtt.id,
       COUNT(DISTINCT CASE WHEN rri.asset_role_type_id IS NOT NULL THEN rri.id ELSE NULL END)    AS asset_roles_required,
       COUNT(DISTINCT CASE
                          WHEN rri.provider_role_type_id IS NOT NULL THEN rri.id
                          ELSE NULL END)                                                         AS provider_roles_required
FROM work_task_type wtt
         LEFT OUTER JOIN resource_requirement_item rri ON wtt.id = rri.work_task_type_id
GROUP BY wtt.id;

CREATE VIEW work_task_type_area_index as
WITH asset_aggregated_data AS (SELECT cc.classification_list  AS asset_classification_list,
                                      SUM(tapwtt_1.task_area) AS asset_classification_total_task_area
                               FROM combined_classifications_on_asset_role_suitability cc
                                        LEFT JOIN task_area_per_work_task_type tapwtt_1
                                                  ON tapwtt_1.id = cc.work_task_type_id
                               GROUP BY cc.classification_list),
     available_assets AS (SELECT cc.classification_list,
                                 COUNT(DISTINCT rs_1.asset_id) AS total_assets_available
                          FROM combined_classifications_on_asset_role_suitability cc
                                   JOIN relevant_asset_role_suitabilities rs_1
                                        ON rs_1.work_task_type_id = cc.work_task_type_id
                          GROUP BY cc.classification_list),
     provider_aggregated_data AS (SELECT cc.classification_list  AS provider_classification_list,
                                         SUM(tapwtt_1.task_area) AS provider_classification_total_task_area
                                  FROM combined_classifications_on_provider_role_suitability cc
                                           LEFT JOIN task_area_per_work_task_type tapwtt_1
                                                     ON tapwtt_1.id = cc.work_task_type_id
                                  GROUP BY cc.classification_list),
     available_providers AS (SELECT cc.classification_list,
                                    COUNT(DISTINCT rs_1.party_id) AS total
                             FROM combined_classifications_on_provider_role_suitability cc
                                      JOIN relevant_provider_role_suitabilities rs_1
                                           ON rs_1.work_task_type_id = cc.work_task_type_id
                             GROUP BY cc.classification_list)
SELECT RANK() OVER (ORDER BY (GREATEST(COALESCE(a_agg.asset_classification_total_task_area, 0::DOUBLE PRECISION) /
                                       COALESCE(aa.total_assets_available, 1::BIGINT)::DOUBLE PRECISION,
                                       COALESCE(p_agg.provider_classification_total_task_area, 0::DOUBLE PRECISION) /
                                       COALESCE(ap.total, 1::BIGINT)::DOUBLE PRECISION)) DESC, tapwtt.task_area DESC, a_cc.work_task_type_id, p_cc.work_task_type_id)::INTEGER                  AS work_task_type_index,
       a_cc.work_task_type_id                                                                                                                                                                   AS id,
       COALESCE(tapwtt.task_area, 0::DOUBLE PRECISION)                                                                                                                                          AS task_area,
       a_cc.classification_list                                                                                                                                                                 AS asset_classification_list,
       p_cc.classification_list                                                                                                                                                                 AS provider_classification_list,
       a_cc.num_inner_sets,
       DENSE_RANK() OVER (ORDER BY (COALESCE(a_agg.asset_classification_total_task_area, 0::DOUBLE PRECISION) /
                                    COALESCE(aa.total_assets_available, 1::BIGINT)::DOUBLE PRECISION) DESC, a_agg.asset_classification_total_task_area DESC, a_cc.classification_list)::INTEGER AS asset_classification_set_id,
       DENSE_RANK() OVER (ORDER BY (COALESCE(p_agg.provider_classification_total_task_area, 0::DOUBLE PRECISION) /
                                    COALESCE(ap.total, 1::BIGINT)::DOUBLE PRECISION) DESC, p_agg.provider_classification_total_task_area DESC, p_cc.classification_list)::INTEGER               AS provider_classification_set_id,
       a_agg.asset_classification_total_task_area                                                                                                                                               AS total_area_for_asset_classification,
       p_agg.provider_classification_total_task_area                                                                                                                                            AS total_area_for_provider_classification,
       ROUND(a_agg.asset_classification_total_task_area /
             COALESCE(aa.total_assets_available, 1::BIGINT)::DOUBLE PRECISION)                                                                                                                  AS ratio_tasks_over_asset_roles,
       ROUND(p_agg.provider_classification_total_task_area /
             COALESCE(ap.total, 1::BIGINT)::DOUBLE PRECISION)                                                                                                                                   AS ratio_tasks_over_provider_roles,
       wttrrc.asset_roles_required,
       wttrrc.provider_roles_required
FROM combined_classifications_on_asset_role_suitability a_cc
         FULL JOIN combined_classifications_on_provider_role_suitability p_cc
                   ON p_cc.work_task_type_id = a_cc.work_task_type_id
         LEFT JOIN relevant_asset_role_suitabilities rs ON rs.work_task_type_id = a_cc.work_task_type_id
         LEFT JOIN relevant_provider_role_suitabilities ps
                   ON ps.work_task_type_id = p_cc.work_task_type_id
         LEFT JOIN task_area_per_work_task_type tapwtt ON tapwtt.id = a_cc.work_task_type_id
         LEFT JOIN available_assets aa ON aa.classification_list = a_cc.classification_list
         LEFT JOIN asset_aggregated_data a_agg ON a_cc.classification_list = a_agg.asset_classification_list
         LEFT JOIN provider_aggregated_data p_agg ON p_cc.classification_list = p_agg.provider_classification_list
         LEFT JOIN available_providers ap ON ap.classification_list = p_cc.classification_list
         JOIN work_task_type_roles_required_counts wttrrc ON tapwtt.id = wttrrc.id
GROUP BY a_cc.work_task_type_id, a_cc.classification_list, a_cc.num_inner_sets, tapwtt.task_area,
         a_agg.asset_classification_total_task_area, aa.total_assets_available, ap.total,
         p_agg.provider_classification_total_task_area, p_cc.classification_list, p_cc.work_task_type_id,
         wttrrc.asset_roles_required, wttrrc.provider_roles_required