create view knowledge_domains_with_parent_and_rgb as
select kd.name,
       kd.short_code,
       kd_parent.name as parent_knowledge_domain,
       ('rgb(' || color.red::text || ' ' || color.green::text || ' ' || color.blue::text || ' ' || round(color.alpha*100/255)::text ||'%)' ) as css_rgb
from knowledge_domain kd
         left outer join color  on kd.color_id = color.id
         left outer join knowledge_domain_closure kdc on kd.id = kdc.child_id
         left outer join knowledge_domain kd_parent on (kd_parent.id = kdc.parent_id and depth = 1)