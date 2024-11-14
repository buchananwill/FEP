create view organization_work_hierarchy as
select
    org.name,
    ot.name as type_name,
    string_agg(org_p.name, ', ') as parent_names,
    wsn.name as work_schema_node_name
from organization org
         left outer join work_schema_node_assignment wsna on org.id = wsna.organization_id
         left outer join work_schema_node wsn on wsna.work_schema_node_id = wsn.id
         left outer join organization_relationship orgr on (org.id = orgr.child_id and orgr.depth = 1)
         left outer join organization org_p on orgr.parent_id = org_p.id
         join organization_type ot on org.type_id = ot.id
group by (org.name, ot.name, wsn.name);