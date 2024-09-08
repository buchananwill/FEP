

drop function public.create_suitability_view(text, text, text);


create function public.create_suitability_view(suitability_table text, resource_entity text, role_entity_type text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW work_task_type_to_%I_suitability_view AS
            SELECT
                rri.work_task_type_id,
                rt_wtt_s.%I_id,
                rt_wtt_s.rating,
                rt_wtt_s.%I_id
            FROM
                resource_requirement_item rri
            JOIN
                %I rt ON rri.%I_id = rt.id
            JOIN
                %I rt_wtt_s
                    ON rt.id = rt_wtt_s.%I_id
                    AND rri.work_task_type_id = rt_wtt_s.work_task_type_id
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
$$;

alter function public.create_suitability_view(text, text, text) owner to postgres;

-- Instance usage to create currently needed views.
select create_suitability_view('provider_role_type_work_task_type_suitability', 'party', 'provider_role_type');
select create_suitability_view('asset_role_work_task_suitability', 'asset', 'asset_role_type');

select create_classification_view('party', 'work_task_type_to_provider_role_type_suitability_view', 'work_task_type');
select create_classification_view('work_task_type', 'work_task_type_to_provider_role_type_suitability_view', 'party');

select create_classification_view('asset', 'work_task_type_to_asset_role_type_suitability_view', 'work_task_type');
select create_classification_view('work_task_type', 'work_task_type_to_asset_role_type_suitability_view', 'asset');

select create_classification_set_view('asset', 'work_task_type');
select create_classification_set_view('party', 'work_task_type');
select create_classification_set_view('work_task_type', 'party');
select create_classification_set_view('work_task_type', 'asset');

select create_complementary_classification_view('work_task_type', 'party', 'provider_role');
select create_complementary_classification_view('work_task_type', 'asset', 'asset_role');
select create_complementary_classification_view('party', 'work_task_type', 'provider_role');
select create_complementary_classification_view('asset', 'work_task_type', 'asset_role');
