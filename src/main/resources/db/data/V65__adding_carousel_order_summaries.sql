create view carousel_order_summaries as
select
    f_name.value as f_name,
    l_name.value as l_name,
    ur.id,
    string_agg(wttv.task_type_name|| '::' || wttv.knowledge_domain_name ||'::'|| wttv.knowledge_level_name, ';' order by coi.preference_position) as order_items
from carousel_order_item coi
         join carousel_order co on coi.carousel_order_id = co.id
         join user_role ur on co.user_role_id = ur.id
         join person p on ur.party_id = p.id
         left outer join person_name l_name on p.id = l_name.person_id and l_name.name_ordinal = 0
         left outer join person_name f_name on p.id = f_name.person_id and f_name.name_ordinal = 1
         join work_project_series_schema wpss on coi.work_project_series_schema_id = wpss.id
         join work_task_type_view wttv on wpss.work_task_type_id = wttv.id
group by (p.id, f_name.value, l_name.value, ur.id);

