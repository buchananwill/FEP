create view work_task_type_view as
select
    wtt.id,
    wttn.name as task_type_name,
    kd.name as knowledge_domain_name,
    kd.short_code,
    kl.name as knowledge_level_name,
    kl.level_ordinal,
    kls.name as knowledge_level_series_name,
    dvt.name as delivery_validation_name
from work_task_type wtt
         join work_task_type_name wttn on wtt.name = wttn.id
         left outer join knowledge_level kl on wtt.knowledge_level_id = kl.id
         left outer join knowledge_domain kd on wtt.knowledge_domain_id = kd.id
         left outer join knowledge_level_series kls on kl.knowledge_level_series_id = kls.id
         left outer join delivery_validation_type dvt on wtt.validation_type_id = dvt.id;