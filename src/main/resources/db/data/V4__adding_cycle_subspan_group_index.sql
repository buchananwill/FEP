CREATE VIEW cycle_subspan_group_aggregate_lists AS
SELECT csgv.cycle_subspan_group_id,
       STRING_AGG(csi.cycle_subspan_index::TEXT, ',' ORDER BY cycle_subspan_index) AS cycle_subspan_index_list,
       csgv.cycle_id
FROM cycle_subspan_group_view csgv
         JOIN cycle_subspan_index csi ON csgv.cycle_subspan_id = csi.id
GROUP BY csgv.cycle_subspan_group_id, csgv.cycle_id, csgv.size;

-- SUPER SET MATCHING
CREATE VIEW cycle_subspan_group_supersets as
WITH SupersetMatches AS (
    -- Step 1: Self-join to find matching values between Entity 4 and others
    SELECT
        csj.cycle_subspan_group_id AS subset_csg,
        csj_super.cycle_subspan_group_id AS superset_csg,
        csj.cycle_subspan_id
    FROM
        cycle_subspan_join csj
            JOIN
        cycle_subspan_join csj_super
        ON
            csj.cycle_subspan_id = csj_super.cycle_subspan_id AND csj.cycle_subspan_group_id <> csj_super.cycle_subspan_group_id
),
     SubsetCheck AS (
         -- Step 2: Aggregate to verify if the superset contains all values of each entity
         SELECT
             subset_csg,
             superset_csg,
             COUNT(DISTINCT cycle_subspan_id)                                                                   AS matched_value_count,
             (SELECT COUNT(DISTINCT cycle_subspan_id) FROM cycle_subspan_join csj WHERE csj.cycle_subspan_group_id = sm.subset_csg) AS total_value_count
         FROM
             SupersetMatches sm
         GROUP BY
             subset_csg, superset_csg
     ),
     ValidPairs AS (
         -- Step 3: Filter entities where all values are matched by the superset
         SELECT
             subset_csg,
             superset_csg
         FROM
             SubsetCheck
         WHERE
             matched_value_count = total_value_count
     ),
     supersetAggregation AS (
         -- Step 4: Aggregate subsets for each superset
         SELECT
             superset_csg,
             STRING_AGG(subset_csg::TEXT, ', ') AS subsets
         FROM
             ValidPairs
         GROUP BY
             superset_csg
     )
-- Step 4: Aggregate the results to get the final list
SELECT
    superset_csg AS cycle_subspan_group_id, -- The superset entity ID
    subsets          -- List of matching subsets
FROM
    supersetaggregation;


CREATE VIEW cycle_subspan_group_index AS
SELECT csgv.cycle_subspan_group_id,
       csgal.cycle_subspan_index_list,
       CAST(RANK() OVER (PARTITION BY csgv.cycle_id ORDER BY csgv.size, csi.cycle_subspan_index) AS INT) as cycle_subspan_group_index,
       CAST(csgv.size AS INT),
       csgv.zero_indexed_cycle_day,
       csgv.cycle_id,
       csgv.group_start_time,
       csgv.group_end_time,
       csg_ss.subsets as subset_id_list
FROM cycle_subspan_group_view csgv
         JOIN cycle_subspan_group_aggregate_lists csgal ON csgv.cycle_subspan_group_id = csgal.cycle_subspan_group_id
         JOIN cycle_subspan_index csi on csi.id = csgv.cycle_subspan_id
         LEFT OUTER JOIN cycle_subspan_group_supersets csg_ss on csg_ss.cycle_subspan_group_id = csgv.cycle_subspan_group_id
WHERE csgv.join_ordinal = 1