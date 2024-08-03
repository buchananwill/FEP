-- 1. Shared Resource View
CREATE VIEW work_task_to_resource_view AS
SELECT
    wtt.id AS work_task_type_id,
    rri.provider_role_type_id,
    rri.asset_role_type_id,
    rri.number_required
FROM
    work_task_type wtt
        JOIN
    work_task_type_resource_requirement wtt_rr ON wtt.work_task_type_resource_requirement_id = wtt_rr.id
        JOIN
    resource_requirement_item rri ON wtt_rr.id = rri.work_task_type_resource_requirement_id;

-- Generalized function to create a classification view.
CREATE OR REPLACE FUNCTION create_classification_view(related_entity text, source_table text, classified_entity text)
    RETURNS void AS $$
BEGIN
    EXECUTE format('
        CREATE VIEW %I_to_%I_classification AS
            SELECT
                %I_id as id,
                STRING_AGG(%I_id::text, '','' ORDER BY %I_id) AS %I_subset,
                DENSE_RANK() OVER (ORDER BY STRING_AGG(%I_id::text, '','' ORDER BY %I_id)) AS %I_to_%I_class
            FROM
                %I
            GROUP BY
                %I_id;
    ',
                   classified_entity,
                   related_entity,
                   classified_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   classified_entity,
                   related_entity,
                   source_table,
                   classified_entity
            );
END;
$$ LANGUAGE plpgsql;

-- Function to create a suitability view, e.g. asset or party.
CREATE OR REPLACE FUNCTION create_suitability_view(suitability_table text, resource_entity text, role_entity_type text)
    RETURNS void AS $$
BEGIN
    EXECUTE format('
        CREATE VIEW work_task_type_to_%I_suitability_view AS
            SELECT
                wtt_rv.work_task_type_id,
                rt_wtt_s.%I_id,
                rt_wtt_s.rating,
                rt_wtt_s.%I_id
            FROM
                work_task_to_resource_view wtt_rv
            JOIN
                %I rt ON wtt_rv.%I_id = rt.id
            JOIN
                %I rt_wtt_s
                    ON rt.id = rt_wtt_s.%I_id
                    AND wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id
            JOIN
                %I r ON r.id = rt_wtt_s.%I_id
            WHERE
                rt_wtt_s.rating > 0;
    ',
                   role_entity_type,
                   resource_entity,
                   role_entity_type,
                   role_entity_type,
                   role_entity_type,
                   suitability_table,
                   role_entity_type,
                   resource_entity,
                   resource_entity
            );
END;
$$ LANGUAGE plpgsql;

-- Instance usage to create currently needed views.
select create_suitability_view('provider_role_type_work_task_type_suitability', 'party', 'provider_role_type');

select create_classification_view('party', 'work_task_type_to_provider_role_type_suitability_view', 'work_task_type');
select create_classification_view('work_task_type', 'work_task_type_to_provider_role_type_suitability_view', 'party');

select create_suitability_view('asset_role_work_task_suitability', 'asset', 'asset_role_type');

select create_classification_view('asset', 'work_task_type_to_asset_role_type_suitability_view', 'work_task_type');
select create_classification_view('work_task_type', 'work_task_type_to_asset_role_type_suitability_view', 'asset');

