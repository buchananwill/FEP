create or replace view person_first_name_last_name as
select pn.person_id, STRING_AGG(COALESCE(pn.value, 'UNKNOWN'), ' ' ORDER BY pn.name_ordinal desc) as first_name_last_name
from person_name pn
         join person on pn.person_id = person.id
where pn.name_ordinal <= 1
group by pn.person_id;

create or replace view user_role_view as
select
    ur.id,
    role.name,
    role.start_date,
    role.thru_date,
    ur.party_id as party_id,
    kls.name as knowledge_level_series_name,
    ur.knowledge_level_series_id as knowledge_level_series_id,
    coalesce(pfnln.first_name_last_name,
             org.name) as party_name,
    case
        when pfnln.person_id is not null then 'PERSON'
        when org.id is not null then 'ORGANIZATION'
        else 'UNKNOWN' -- Optional: for cases where neither match
        end as party_type,
    p.date_of_birth,
    urt.name as user_role_type_name,
    urt.id as user_role_type_id
from user_role ur
         join role on ur.id = role.id
         join knowledge_level_series kls on ur.knowledge_level_series_id = kls.id
         left outer join person_first_name_last_name pfnln on pfnln.person_id = ur.party_id
         left outer join organization org on ur.party_id = org.id
         join party p on ur.party_id = p.id
         join user_role_type urt on ur.user_role_type_id = urt.id;
