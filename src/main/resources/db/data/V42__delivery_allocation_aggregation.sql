CREATE VIEW expanded_delivery_allocations AS
SELECT id,
       size,
       work_project_series_schema_id,
       generate_series(1, count) AS allocation_index
FROM delivery_allocation;

CREATE VIEW work_project_series_schema_total_count AS
SELECT work_project_series_schema_id,
       COUNT(*) AS total_count
FROM expanded_delivery_allocations
GROUP BY work_project_series_schema_id;

CREATE VIEW ranked_expanded_allocations AS
(
SELECT work_project_series_schema_id,
       size,
       allocation_index,
       ROW_NUMBER() OVER (PARTITION BY work_project_series_schema_id ORDER BY size DESC) AS rank
FROM expanded_delivery_allocations
    );