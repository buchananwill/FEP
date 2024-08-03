

create function public.create_classification_set_view(classified_entity text, other_entity text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW %I_to_%I_classification_set AS
        SELECT
            classification_set_id as id,
            string_agg(cv.id::text, '',''::text
                          ORDER BY cv.id) AS %I_subset,
            cv.%I_subset
        FROM
            %I_to_%I_classification cv
        GROUP BY classification_set_id, cv.%I_subset;
    ',
                   classified_entity,
                   other_entity,
                   classified_entity,
                   other_entity,
                   classified_entity,
                   other_entity,
                   other_entity
            );
END;
$$;

select create_classification_set_view('asset', 'work_task_type');
select create_classification_set_view('party', 'work_task_type');
select create_classification_set_view('work_task_type', 'party');
select create_classification_set_view('work_task_type', 'asset');