create or replace view parallel_wps_needed_for_carousel_options
            (carousel_option_id, work_schema_id, breakpoint, user_count, courses_needed) as
SELECT coi.assigned_carousel_option_id                                       AS carousel_option_id,
       coi.work_schema_id,
       wpss.user_to_provider_ratio                                           AS breakpoint,
       COUNT(coi.*)                                                          AS user_count,
       CEILING(COUNT(coi.*)::DOUBLE PRECISION / wpss.user_to_provider_ratio) AS courses_needed
FROM carousel_order_item coi
         JOIN work_schema wpss ON coi.work_schema_id = wpss.id
WHERE coi.active = TRUE AND coi.assigned_carousel_option_id IS NOT NULL
GROUP BY wpss.user_to_provider_ratio, coi.work_schema_id, coi.assigned_carousel_option_id;

