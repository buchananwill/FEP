create view asset_role_suitability_summary as
select
    ass.name,
    asst.name as asset_type_name,
    asst.is_moveable as is_moveable,
    art.name as asset_role_type_name,
    wttv.task_type_name,
    wttv.knowledge_domain_name,
    wttv.knowledge_level_name,
    wtt_prt_sv.rating
from asset ass
         join work_task_type_to_asset_role_type_suitability_view wtt_prt_sv on wtt_prt_sv.asset_id = ass.id
         join work_task_type_view wttv on wttv.id = wtt_prt_sv.work_task_type_id
         join asset_type asst on ass.type_id = asst.id
         join asset_role_type art on wtt_prt_sv.asset_role_type_id = art.id

