create view person_provider_suitability_summary as
select
    pn_first.value as first_name,
    pn_last.value as last_name,
    prt.name as provider_role_type_name,
    wttv.task_type_name,
    wttv.knowledge_domain_name,
    wttv.knowledge_level_name,
    wtt_prt_sv.rating
from person p
         join work_task_type_to_provider_role_type_suitability_view wtt_prt_sv on wtt_prt_sv.party_id = p.id
         join work_task_type_view wttv on wttv.id = wtt_prt_sv.work_task_type_id
         left outer join person_name pn_first on (p.id = pn_first.person_id and pn_first.name_ordinal = 1)
         left outer join person_name pn_last on  (p.id = pn_last.person_id and pn_last.name_ordinal = 0)
         join provider_role_type prt on wtt_prt_sv.provider_role_type_id = prt.id

