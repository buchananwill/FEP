create function public.create_complementary_classification_view(classified_entity text, other_entity text, role_entity text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW %I_to_%I_to_%I_classification_set as
            select distinct %I_id as id, classification_set_id
            from %I_to_%I_classification cv
            join work_task_type_to_%I_type_suitability_view sv on cv.id = sv.work_task_type_id
            join %I oe on sv.%I_id = oe.id;
    ',
                   other_entity,
                   classified_entity,
                   other_entity,
                   other_entity,
                   classified_entity,
                   other_entity,
                   role_entity,
                   other_entity,
                   other_entity,
                   other_entity
            );
END;
$$;

select create_complementary_classification_view('work_task_type', 'party', 'provider_role');
select create_complementary_classification_view('work_task_type', 'asset', 'asset_role');
select create_complementary_classification_view('party', 'work_task_type', 'provider_role');
select create_complementary_classification_view('asset', 'work_task_type', 'asset_role');
