CREATE VIEW cycle_subspan_group_aggregate_lists AS
SELECT csgv.cycle_subspan_group_id,
       STRING_AGG(csi.cycle_subspan_index::TEXT, ',' ORDER BY cycle_subspan_index) AS cycle_subspan_index_list,
       csgv.cycle_id
FROM cycle_subspan_group_view csgv
         JOIN cycle_subspan_index csi ON csgv.cycle_subspan_id = csi.id
GROUP BY csgv.cycle_subspan_group_id, csgv.cycle_id, csgv.size;

CREATE VIEW cycle_subspan_group_index AS
SELECT csgv.cycle_subspan_group_id,
       csgal.cycle_subspan_index_list,
       CAST(RANK() OVER (PARTITION BY csgv.cycle_id ORDER BY csgv.size, csi.cycle_subspan_index) AS INT) as cycle_subspan_group_index,
       csgv.cycle_id
FROM cycle_subspan_group_view csgv
         JOIN cycle_subspan_group_aggregate_lists csgal ON csgv.cycle_subspan_group_id = csgal.cycle_subspan_group_id
         JOIN cycle_subspan_index csi on csi.id = csgv.cycle_subspan_id
WHERE csgv.join_ordinal = 1