create function public.create_complementary_classification_view(classified_entity text, other_entity text, role_entity text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW %I_to_%I_to_%I_classification as
            select distinct %I_id as id, classification_set_id
            from %I_to_%I_classification cv
            join work_task_type_to_%I_type_suitability_view sv on cv.id = sv.%I_id
            join %I oe on sv.%I_id = oe.id;
    ',
                   other_entity, -- 1
                   classified_entity, --2
                   other_entity, --3
                   other_entity, --4
                   classified_entity, --5
                   other_entity, --6
                   role_entity, --7
                   classified_entity, --8
                   other_entity, --9
                   other_entity --10
            );
END;
$$;

select create_complementary_classification_view('work_task_type', 'party', 'provider_role');
select create_complementary_classification_view('work_task_type', 'asset', 'asset_role');
select create_complementary_classification_view('party', 'work_task_type', 'provider_role');
select create_complementary_classification_view('asset', 'work_task_type', 'asset_role');
