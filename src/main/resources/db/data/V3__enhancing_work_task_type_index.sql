DROP VIEW work_task_type_area_index;

CREATE VIEW work_task_type_area_index AS
    -- Aggregate the area across each classification
WITH asset_aggregated_data AS (
    SELECT cc.classification_list AS asset_classification_list,
           SUM(tapwtt.task_area)  AS asset_classification_total_task_area
    FROM combined_classifications_on_asset_role_suitability cc
             LEFT OUTER JOIN task_area_per_work_task_type tapwtt ON tapwtt.id = cc.work_task_type_id
    GROUP BY cc.classification_list),

     -- Count the distinct assets available for each classification
     available_assets AS (
         SELECT cc.classification_list,
                COUNT(DISTINCT rs.asset_id) AS total_assets_available
         FROM combined_classifications_on_asset_role_suitability cc
                  JOIN relevant_asset_role_suitabilities rs ON rs.work_task_type_id = cc.work_task_type_id
         GROUP BY cc.classification_list),

     -- Aggregate the area across each classification
     provider_aggregated_data AS (SELECT cc.classification_list AS provider_classification_list,
                                         SUM(tapwtt.task_area)  AS provider_classification_total_task_area
                                  FROM combined_classifications_on_provider_role_suitability cc
                                           LEFT OUTER JOIN task_area_per_work_task_type tapwtt ON tapwtt.id = cc.work_task_type_id
                                  GROUP BY cc.classification_list),

     -- Count the distinct assets available for each classification
     available_providers AS (
         SELECT cc.classification_list,
                COUNT(DISTINCT rs.party_id) AS total
         FROM combined_classifications_on_provider_role_suitability cc
                  JOIN relevant_provider_role_suitabilities rs ON rs.work_task_type_id = cc.work_task_type_id
         GROUP BY cc.classification_list)

-- Combine the results
SELECT
            CAST(rank() OVER (
        ORDER BY
            GREATEST(COALESCE(a_agg.asset_classification_total_task_area, 0) / COALESCE(aa.total_assets_available, 1), COALESCE(p_agg.provider_classification_total_task_area, 0) / COALESCE(ap.total, 1)) DESC,
            tapwtt.task_area DESC,
            a_cc.work_task_type_id,
            p_cc.work_task_type_id
        ) AS INT) AS work_task_type_index,
    a_cc.work_task_type_id as id,
       COALESCE(tapwtt.task_area, 0)                                                              AS task_area,
       a_cc.classification_list                                                                   AS asset_classification_list,
       p_cc.classification_list                                                                   AS provider_classification_list,
       a_cc.num_inner_sets,
       CAST(DENSE_RANK() OVER (
           ORDER BY
               -- Rank by most constrained classifications,
               COALESCE(a_agg.asset_classification_total_task_area, 0) / COALESCE(aa.total_assets_available, 1) DESC,
               -- then largest volume,
               a_agg.asset_classification_total_task_area DESC,
               -- then tie-break,
               a_cc.classification_list
           ) AS INT)                                                                                      AS asset_classification_set_id,
       CAST(DENSE_RANK() OVER (
           ORDER BY
               -- Rank by most constrained classifications,
               COALESCE(p_agg.provider_classification_total_task_area, 0) / COALESCE(ap.total, 1) DESC,
               -- then largest volume,
               p_agg.provider_classification_total_task_area DESC,
               -- then tie-break,
               p_cc.classification_list
           ) AS INT)                                                                                      AS provider_classification_set_id,
       a_agg.asset_classification_total_task_area                                                 AS total_area_for_asset_classification,
       p_agg.provider_classification_total_task_area                                              AS total_area_for_provider_classification,
       ROUND(a_agg.asset_classification_total_task_area / COALESCE(aa.total_assets_available, 1)) AS ratio_tasks_over_asset_roles,
       ROUND(p_agg.provider_classification_total_task_area / COALESCE(ap.total, 1)) as ratio_tasks_over_provider_roles
FROM combined_classifications_on_asset_role_suitability a_cc
         -- FULL because we need to capture work task types that are missing either provider or asset role suitabilities/availabilities
         FULL OUTER JOIN combined_classifications_on_provider_role_suitability p_cc
                         ON p_cc.work_task_type_id = a_cc.work_task_type_id
    -- LEFT because we only should be keeping the WTT that don't match any suitabilities.
         LEFT OUTER JOIN relevant_asset_role_suitabilities rs ON rs.work_task_type_id = a_cc.work_task_type_id
         LEFT OUTER JOIN relevant_provider_role_suitabilities ps ON ps.work_task_type_id = p_cc.work_task_type_id
         LEFT OUTER JOIN task_area_per_work_task_type tapwtt ON tapwtt.id = a_cc.work_task_type_id
         LEFT OUTER JOIN available_assets aa ON aa.classification_list = a_cc.classification_list
         LEFT OUTER JOIN asset_aggregated_data a_agg ON a_cc.classification_list = a_agg.asset_classification_list
         LEFT OUTER JOIN provider_aggregated_data p_agg ON p_cc.classification_list = p_agg.provider_classification_list
         LEFT OUTER JOIN available_providers ap ON ap.classification_list = p_cc.classification_list
GROUP BY a_cc.work_task_type_id, a_cc.classification_list, a_cc.num_inner_sets, tapwtt.task_area,
         a_agg.asset_classification_total_task_area, aa.total_assets_available, ap.total,
         p_agg.provider_classification_total_task_area, p_cc.classification_list, p_cc.work_task_type_id;
