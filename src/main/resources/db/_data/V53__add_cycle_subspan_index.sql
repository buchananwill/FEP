create view cycle_subspan_index as
SELECT
            ROW_NUMBER() OVER (partition by cssev.cycle_id ORDER BY cssev.zero_indexed_cycle_day, cssev.start_time) AS cycle_subspan_index,
            cssev.id
FROM
    cycle_subspan_start_end_time_view cssev
ORDER BY
    cssev.start_time;