create view work_task_type_area_index as
SELECT
            ROW_NUMBER() OVER (ORDER BY tabwtt.task_area desc) AS work_task_type_index,
            tabwtt.id,
            tabwtt.task_area
FROM
    org_1.task_area_per_work_task_type tabwtt
ORDER BY
    tabwtt.task_area;