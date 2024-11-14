create view carousel_order_summaries as
select
    f_name.value as f_name,
    l_name.value as l_name,
    par.date_of_birth,
    ur.id,
    cg.name as carousel_group_name,
    string_agg(wpss.task_type_name|| '::' || wpss.knowledge_domain_name ||'::'|| wpss.knowledge_level_name || '::' || wpss.allocation_list, ';' order by coi.preference_position) as order_items
from carousel_order_item coi
         join carousel_order co on coi.carousel_order_id = co.id
         join user_role ur on co.user_role_id = ur.id
         join person p on ur.party_id = p.id
         left outer join person_name l_name on p.id = l_name.person_id and l_name.name_ordinal = 0
         left outer join person_name f_name on p.id = f_name.person_id and f_name.name_ordinal = 1
         join work_project_series_schema_summary wpss on coi.work_project_series_schema_id = wpss.id
         join party par on p.id = par.id
         join carousel_group cg on co.carousel_group_id = cg.work_schema_node_id
group by (p.id, f_name.value, l_name.value, ur.id, par.date_of_birth, cg.name);



alter table org_example.user_role
    alter column knowledge_level_series_id drop not null;