create database future_education_paradigm
    with owner postgres;

create sequence public.sequence_schema_collection_item_seq
    increment by 50;

alter sequence public.sequence_schema_collection_item_seq owner to postgres;

create sequence public.work_project_collection_seq
    increment by 50;

alter sequence public.work_project_collection_seq owner to postgres;

create sequence public.work_task_type_asset_role_type_requirement_seq
    increment by 50;

alter sequence public.work_task_type_asset_role_type_requirement_seq owner to postgres;

create sequence public.asset_classification_item_seq
    increment by 50;

alter sequence public.asset_classification_item_seq owner to postgres;

create sequence public.asset_closure_seq
    increment by 50;

alter sequence public.asset_closure_seq owner to postgres;

create sequence public.asset_role_seq
    increment by 50;

alter sequence public.asset_role_seq owner to postgres;

create sequence public.asset_role_type_closure_seq
    increment by 50;

alter sequence public.asset_role_type_closure_seq owner to postgres;

create sequence public.asset_role_type_seq
    increment by 50;

alter sequence public.asset_role_type_seq owner to postgres;

create sequence public.asset_seq
    increment by 50;

alter sequence public.asset_seq owner to postgres;

create sequence public.asset_type_closure_seq
    increment by 50;

alter sequence public.asset_type_closure_seq owner to postgres;

create sequence public.asset_type_seq
    increment by 50;

alter sequence public.asset_type_seq owner to postgres;

create sequence public.bandwidth_feasibility_layer_item_seq
    increment by 50;

alter sequence public.bandwidth_feasibility_layer_item_seq owner to postgres;

create sequence public.bandwidth_feasibility_layer_seq
    increment by 50;

alter sequence public.bandwidth_feasibility_layer_seq owner to postgres;

create sequence public.carousel_group_option_seq
    increment by 50;

alter sequence public.carousel_group_option_seq owner to postgres;

create sequence public.carousel_option_seq
    increment by 50;

alter sequence public.carousel_option_seq owner to postgres;

create sequence public.carousel_order_item_seq
    increment by 50;

alter sequence public.carousel_order_item_seq owner to postgres;

create sequence public.cycle_layer_item_seq
    increment by 50;

alter sequence public.cycle_layer_item_seq owner to postgres;

create sequence public.cycle_layer_seq
    increment by 50;

alter sequence public.cycle_layer_seq owner to postgres;

create sequence public.cycle_seq
    increment by 50;

alter sequence public.cycle_seq owner to postgres;

create sequence public.cycle_subspan_group_snapshot_seq
    increment by 50;

alter sequence public.cycle_subspan_group_snapshot_seq owner to postgres;

create sequence public.cycle_subspan_join_seq
    increment by 50;

alter sequence public.cycle_subspan_join_seq owner to postgres;

create sequence public.cycle_subspan_seq
    increment by 50;

alter sequence public.cycle_subspan_seq owner to postgres;

create sequence public.delivery_allocation_seq
    increment by 50;

alter sequence public.delivery_allocation_seq owner to postgres;

create sequence public.delivery_validation_type_seq
    increment by 50;

alter sequence public.delivery_validation_type_seq owner to postgres;

create sequence public.event_attendance_seq
    increment by 50;

alter sequence public.event_attendance_seq owner to postgres;

create sequence public.event_reason_seq
    increment by 50;

alter sequence public.event_reason_seq owner to postgres;

create sequence public.feasibility_report_seq
    increment by 50;

alter sequence public.feasibility_report_seq owner to postgres;

create sequence public.force_graph_attributes_seq
    increment by 50;

alter sequence public.force_graph_attributes_seq owner to postgres;

create sequence public.knowledge_domain_seq
    increment by 50;

alter sequence public.knowledge_domain_seq owner to postgres;

create sequence public.knowledge_level_seq
    increment by 50;

alter sequence public.knowledge_level_seq owner to postgres;

create sequence public.node_assignment_feasibility_seq
    increment by 50;

alter sequence public.node_assignment_feasibility_seq owner to postgres;

create sequence public.node_cycle_feasibility_seq
    increment by 50;

alter sequence public.node_cycle_feasibility_seq owner to postgres;

create sequence public.organization_relationship_seq
    increment by 50;

alter sequence public.organization_relationship_seq owner to postgres;

create sequence public.organization_type_closure_seq
    increment by 50;

alter sequence public.organization_type_closure_seq owner to postgres;

create sequence public.organization_type_seq
    increment by 50;

alter sequence public.organization_type_seq owner to postgres;

create sequence public.party_graph_node_seq
    increment by 50;

alter sequence public.party_graph_node_seq owner to postgres;

create sequence public.party_graph_seq
    increment by 50;

alter sequence public.party_graph_seq owner to postgres;

create sequence public.party_relationship_seq
    increment by 50;

alter sequence public.party_relationship_seq owner to postgres;

create sequence public.party_relationship_type_seq
    increment by 50;

alter sequence public.party_relationship_type_seq owner to postgres;

create sequence public.party_role_relationship_seq
    increment by 50;

alter sequence public.party_role_relationship_seq owner to postgres;

create sequence public.party_seq
    increment by 50;

alter sequence public.party_seq owner to postgres;

create sequence public.person_name_join_seq
    increment by 50;

alter sequence public.person_name_join_seq owner to postgres;

create sequence public.person_name_seq
    increment by 50;

alter sequence public.person_name_seq owner to postgres;

create sequence public.provider_role_type_classification_item_seq
    increment by 50;

alter sequence public.provider_role_type_classification_item_seq owner to postgres;

create sequence public.provider_role_type_closure_seq
    increment by 50;

alter sequence public.provider_role_type_closure_seq owner to postgres;

create sequence public.provider_role_type_seq
    increment by 50;

alter sequence public.provider_role_type_seq owner to postgres;

create sequence public.resource_requirement_item_seq
    increment by 50;

alter sequence public.resource_requirement_item_seq owner to postgres;

create sequence public.revinfo_seq
    increment by 50;

alter sequence public.revinfo_seq owner to postgres;

create sequence public.role_availability_seq
    increment by 50;

alter sequence public.role_availability_seq owner to postgres;

create sequence public.role_seq
    increment by 50;

alter sequence public.role_seq owner to postgres;

create sequence public.schedule_seq
    increment by 50;

alter sequence public.schedule_seq owner to postgres;

create sequence public.service_category_seq
    increment by 50;

alter sequence public.service_category_seq owner to postgres;

create sequence public.static_delivery_allocation_item_seq
    increment by 50;

alter sequence public.static_delivery_allocation_item_seq owner to postgres;

create sequence public.static_delivery_allocation_seq
    increment by 50;

alter sequence public.static_delivery_allocation_seq owner to postgres;

create sequence public.task_sequence_schema_seq
    increment by 50;

alter sequence public.task_sequence_schema_seq owner to postgres;

create sequence public.task_type_classification_feasibility_seq
    increment by 50;

alter sequence public.task_type_classification_feasibility_seq owner to postgres;

create sequence public.task_type_classification_item_seq
    increment by 50;

alter sequence public.task_type_classification_item_seq owner to postgres;

create sequence public.task_type_classification_seq
    increment by 50;

alter sequence public.task_type_classification_seq owner to postgres;

create sequence public.time_span_seq
    increment by 50;

alter sequence public.time_span_seq owner to postgres;

create sequence public.user_role_type_closure_seq
    increment by 50;

alter sequence public.user_role_type_closure_seq owner to postgres;

create sequence public.user_role_type_seq
    increment by 50;

alter sequence public.user_role_type_seq owner to postgres;

create sequence public.work_project_seq
    increment by 50;

alter sequence public.work_project_seq owner to postgres;

create sequence public.work_project_series_assignment_seq
    increment by 50;

alter sequence public.work_project_series_assignment_seq owner to postgres;

create sequence public.work_project_series_enrollment_seq
    increment by 50;

alter sequence public.work_project_series_enrollment_seq owner to postgres;

create sequence public.work_project_series_metric_seq
    increment by 50;

alter sequence public.work_project_series_metric_seq owner to postgres;

create sequence public.work_project_series_node_link_seq
    increment by 50;

alter sequence public.work_project_series_node_link_seq owner to postgres;

create sequence public.work_schema_closure_seq
    increment by 50;

alter sequence public.work_schema_closure_seq owner to postgres;

create sequence public.work_schema_node_assignment_seq
    increment by 50;

alter sequence public.work_schema_node_assignment_seq owner to postgres;

create sequence public.work_schema_node_seq
    increment by 50;

alter sequence public.work_schema_node_seq owner to postgres;

create sequence public.work_task_series_seq
    increment by 50;

alter sequence public.work_task_series_seq owner to postgres;

create sequence public.work_task_series_unit_enrollment_seq
    increment by 50;

alter sequence public.work_task_series_unit_enrollment_seq owner to postgres;

create sequence public.work_task_series_unit_seq
    increment by 50;

alter sequence public.work_task_series_unit_seq owner to postgres;

create sequence public.work_task_type_closure_seq
    increment by 50;

alter sequence public.work_task_type_closure_seq owner to postgres;

create sequence public.work_task_type_cycle_layer_exclusion_seq
    increment by 50;

alter sequence public.work_task_type_cycle_layer_exclusion_seq owner to postgres;

create sequence public.work_task_type_resource_requirement_seq
    increment by 50;

alter sequence public.work_task_type_resource_requirement_seq owner to postgres;

create sequence public.work_task_type_seq
    increment by 50;

alter sequence public.work_task_type_seq owner to postgres;

create sequence public.work_task_utilization_seq
    increment by 50;

alter sequence public.work_task_utilization_seq owner to postgres;

create table public.work_project_collection
(
    id bigint not null
        primary key
);

alter table public.work_project_collection
    owner to postgres;

create table public.asset_role_type
(
    id   bigint not null
        primary key,
    name varchar(255)
        unique
);

alter table public.asset_role_type
    owner to postgres;

create table public.asset_role_type_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fkeoh71vky1c3gulanuxvq1cqgc
            references public.asset_role_type,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fkmgf45iepsou85ych44ebfqcpb
            references public.asset_role_type,
    constraint uc_assetroletypeclosure
        unique (parent_id, child_id)
);

alter table public.asset_role_type_closure
    owner to postgres;

create table public.asset_type
(
    is_moveable boolean,
    id          bigint not null
        primary key,
    name        varchar(255)
        unique,
    unique (name, is_moveable),
    constraint uk44v8iavhqtak53klgwng3oq53
        unique (name, is_moveable)
);

alter table public.asset_type
    owner to postgres;

create table public.asset_type_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fk21v3vjtaklgkked4tj1t7rlq5
            references public.asset_type,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fk2hl3k5t3bpsxwlrd25s22t2iy
            references public.asset_type
);

alter table public.asset_type_closure
    owner to postgres;

create table public.carousel
(
    carousel_ordinal    integer,
    work_schema_node_id bigint
        unique,
    carousel_group_id   uuid not null,
    id                  uuid not null
        primary key,
    name                varchar(255)
);

alter table public.carousel
    owner to postgres;

create table public.cycle
(
    cycledayzero       smallint
        constraint cycle_cycledayzero_check
            check ((cycledayzero >= 0) AND (cycledayzero <= 6)),
    cyclelengthinweeks integer,
    max_group_size     integer not null,
    id                 bigint  not null
        primary key
);

alter table public.cycle
    owner to postgres;

create table public.cycle_layer
(
    cycle_id bigint
        constraint fkblax0wkq84jysbna4jg9ch0k7
            references public.cycle,
    id       bigint not null
        primary key
);

alter table public.cycle_layer
    owner to postgres;

create table public.cycle_subspan_group
(
    size integer not null,
    id   uuid    not null
        primary key
);

alter table public.cycle_subspan_group
    owner to postgres;

create table public.cycle_layer_item
(
    cycle_layer_id         bigint not null
        constraint fkcsx7klw0a90gi8504o4ip2d3n
            references public.cycle_layer,
    id                     bigint not null
        primary key,
    cycle_subspan_group_id uuid   not null
        constraint fkdeyn5gvuaex7iwrce4q6f5na1
            references public.cycle_subspan_group,
    constraint uc_cyclelayeritem
        unique (cycle_layer_id, cycle_subspan_group_id)
);

alter table public.cycle_layer_item
    owner to postgres;

create table public.delivery_validation_type
(
    id   bigint not null
        primary key,
    name varchar(255)
);

alter table public.delivery_validation_type
    owner to postgres;

create table public.event_reason
(
    reason char   not null,
    id     bigint not null
        primary key
);

alter table public.event_reason
    owner to postgres;

create table public.feasibility_report
(
    cycle_subspan_count_snapshot integer      not null,
    creation_time                timestamp(6) not null,
    cycle_id                     bigint       not null
        constraint fkbmflrsk5gf0isc8qh74jvur3t
            references public.cycle,
    id                           bigint       not null
        primary key,
    report_status                varchar(255) not null
        constraint feasibility_report_report_status_check
            check ((report_status)::text = ANY
                   ((ARRAY ['PENDING'::character varying, 'PASS'::character varying, 'FAIL'::character varying])::text[]))
);

alter table public.feasibility_report
    owner to postgres;

create table public.force_graph_attributes
(
    center_strength        real,
    collide_strength       real,
    force_radial_strength  real,
    force_radial_x         real,
    force_radial_y         real,
    force_x_strength       real,
    force_y_strength       real,
    link_distance          real,
    link_strength          real,
    many_body_max_distance real,
    many_body_min_distance real,
    many_body_strength     real,
    many_body_theta        real,
    id                     bigint not null
        primary key
);

alter table public.force_graph_attributes
    owner to postgres;

create table public.interaction_based_validation
(
    id bigint not null
        primary key
        constraint fki34gj4j9n0tk7tg9cbgi4xba1
            references public.delivery_validation_type
);

alter table public.interaction_based_validation
    owner to postgres;

create table public.organization_type
(
    id   bigint not null
        primary key,
    name varchar(255)
        unique
        constraint uc_organization_type_name
            unique
);

alter table public.organization_type
    owner to postgres;

create table public.organization_type_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fkmw37tuqfpw2yqpp8a8n7xna4a
            references public.organization_type,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fklcgq4umyf1it07x54065b3dsy
            references public.organization_type,
    constraint uc_organization_type_closure
        unique (parent_id, child_id)
);

alter table public.organization_type_closure
    owner to postgres;

create table public.outcome_based_validation
(
    success boolean,
    id      bigint not null
        primary key
        constraint fk8iqpqxvngdpytgpqpoyo3knep
            references public.delivery_validation_type
);

alter table public.outcome_based_validation
    owner to postgres;

create table public.party
(
    dateofbirth date,
    id          bigint not null
        primary key
);

alter table public.party
    owner to postgres;

create table public.asset
(
    id         bigint not null
        primary key,
    owner_id   bigint
        constraint fkikbpv6f2v97341nbvvqhnrdp4
            references public.party,
    type_id    bigint
        constraint fksna9pjyjry5plrrylta0rplle
            references public.asset_type,
    asset_code varchar(255)
        unique
        constraint uk_34u2brt6homsb3p2eq50yy27b
            unique,
    name       varchar(255)
);

alter table public.asset
    owner to postgres;

create table public.asset_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fk4x9bff7y1x2ambk6xp5yuhuo3
            references public.asset,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fk1inxq59vcgrq9tancblfqf3u0
            references public.asset,
    constraint uc_asset_closure
        unique (child_id, depth)
);

alter table public.asset_closure
    owner to postgres;

create table public.asset_role
(
    asset_id bigint
        constraint fkoxa0xqdyhl0vr0f6lsbq2uufy
            references public.asset,
    id       bigint not null
        primary key,
    type_id  bigint
        constraint fkgxgbtd513etamtoi0w1udtmd1
            references public.asset_role_type,
    name     varchar(255)
);

alter table public.asset_role
    owner to postgres;

create table public.organization
(
    id      bigint not null
        primary key
        constraint fkailb6lqw031h08ofia5xhhlcp
            references public.party,
    type_id bigint
        constraint fkd1x4jwxmdh2u6tjvv6qby4nro
            references public.organization_type,
    name    varchar(255)
        unique
);

alter table public.organization
    owner to postgres;

create table public.organization_relationship
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fkorff7yr3ad9cpolcaikmd3l21
            references public.organization,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fkmc8bm8h38gpm8hye96eqt0lfl
            references public.organization,
    constraint uc_organization_relationship
        unique (parent_id, child_id)
);

alter table public.organization_relationship
    owner to postgres;

create table public.party_graph_node
(
    id       bigint not null
        primary key,
    party_id bigint not null
        constraint fk4nb9gw6a3m6ghb5f1ux440a9e
            references public.party
);

alter table public.party_graph_node
    owner to postgres;

create table public.party_graph
(
    id                     bigint not null
        primary key,
    representative_node_id bigint not null
        unique
        constraint fk5iigdxddf5qcvei3ajuudtgpp
            references public.party_graph_node,
    graph_name             varchar(255)
        unique
);

alter table public.party_graph
    owner to postgres;

create table public.party_relationship_type
(
    hierarchical  boolean      not null,
    id            bigint       not null
        primary key,
    parenttype_id bigint
        constraint fk3vy6bvgw2q0m344p6a6qmlp8v
            references public.party_relationship_type,
    name          varchar(255) not null
        constraint uc_party_relationship_type_name
            unique
);

alter table public.party_relationship_type
    owner to postgres;

create table public.party_relationship
(
    depth                   integer not null,
    weighting               real    not null,
    child_id                bigint
        constraint fk9g63va0udjvmmxuno25gj64s8
            references public.party_graph_node,
    id                      bigint  not null
        primary key,
    parent_id               bigint
        constraint fk4cevb3la08fvp6gni0h3c3xc4
            references public.party_graph_node,
    party_relationship_type bigint
        constraint fk4xg561rxjakxuv7unxlso1l3c
            references public.party_relationship_type,
    name                    varchar(255),
    constraint party_relationship_child_id_parent_id_party_relationship_ty_key
        unique (child_id, parent_id, party_relationship_type, name),
    constraint uknq82xteab42g654k6fgcitlmf
        unique (child_id, parent_id, party_relationship_type, name)
);

alter table public.party_relationship
    owner to postgres;

create table public.person
(
    id                             bigint       not null
        primary key
        constraint fk4ll9qeohxl5nsu8odm8qqwof3
            references public.party,
    person_name_splitting_strategy varchar(255) not null
        constraint person_person_name_splitting_strategy_check
            check ((person_name_splitting_strategy)::text = ANY
                   ((ARRAY ['FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND'::character varying, 'PERSONAL_NAME_FIRST_FAMILY_NAME_LAST'::character varying])::text[]))
);

alter table public.person
    owner to postgres;

create table public.person_name
(
    id    bigint not null
        primary key,
    value varchar(255)
);

alter table public.person_name
    owner to postgres;

create table public.person_name_join
(
    name_ordinal   smallint not null,
    id             bigint   not null
        primary key,
    person_id      bigint   not null
        constraint fkdjxhx8v4h6uflx0bq62wxxffp
            references public.person,
    person_name_id bigint   not null
        constraint fkbxwye4d0b0cm7hn8ytlt6bakh
            references public.person_name,
    constraint uc_personnamejoin_person_id
        unique (person_id, name_ordinal)
);

alter table public.person_name_join
    owner to postgres;

create table public.provider_role_type
(
    id   bigint       not null
        primary key,
    name varchar(255) not null
        unique
);

alter table public.provider_role_type
    owner to postgres;

create table public.provider_role_type_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fkdd85lx1auyw0inlpjw1shcy4e
            references public.provider_role_type,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fkyalte5iurty4d5iwxvippqiu
            references public.provider_role_type
);

alter table public.provider_role_type_closure
    owner to postgres;

create table public.revinfo
(
    rev      integer not null
        primary key,
    revtstmp bigint
);

alter table public.revinfo
    owner to postgres;

create table public.work_task_type_asset_role_type_requirement_aud
(
    rev                integer not null
        constraint fkcdjtume9i66l87uxtvaythrok
            references public.revinfo,
    revtype            smallint,
    asset_role_type_id bigint,
    id                 bigint  not null,
    work_task_type_id  bigint,
    primary key (rev, id)
);

alter table public.work_task_type_asset_role_type_requirement_aud
    owner to postgres;

create table public.asset_aud
(
    rev        integer not null
        constraint fkqqve99wsaig7pi1b3oy5u3xto
            references public.revinfo,
    revtype    smallint,
    id         bigint  not null,
    owner_id   bigint,
    type_id    bigint,
    asset_code varchar(255),
    name       varchar(255),
    primary key (rev, id)
);

alter table public.asset_aud
    owner to postgres;

create table public.asset_closure_aud
(
    rev       integer not null
        constraint fkrf36v5vl0usy1fl0tx0dpepqj
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.asset_closure_aud
    owner to postgres;

create table public.asset_role_aud
(
    rev      integer not null
        constraint fkohkuumdfcggaqodo0vojal5k0
            references public.revinfo,
    revtype  smallint,
    asset_id bigint,
    id       bigint  not null,
    type_id  bigint,
    name     varchar(255),
    primary key (rev, id)
);

alter table public.asset_role_aud
    owner to postgres;

create table public.asset_role_type_aud
(
    rev     integer not null
        constraint fkiwqbl6hxk462xdrmwurks3kwu
            references public.revinfo,
    revtype smallint,
    id      bigint  not null,
    name    varchar(255),
    primary key (rev, id)
);

alter table public.asset_role_type_aud
    owner to postgres;

create table public.asset_role_type_closure_aud
(
    rev       integer not null
        constraint fkiixooy2xqibwhh6hg70qplab9
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.asset_role_type_closure_aud
    owner to postgres;

create table public.asset_role_work_task_suitability_aud
(
    rev                integer not null
        constraint fk8kkx302xmnedc8ullhier5q2u
            references public.revinfo,
    revtype            smallint,
    rating             real,
    asset_id           bigint,
    asset_role_type_id bigint,
    id                 bigint  not null,
    work_task_type_id  bigint,
    primary key (rev, id)
);

alter table public.asset_role_work_task_suitability_aud
    owner to postgres;

create table public.asset_type_aud
(
    rev         integer not null
        constraint fkew0seqk85hangu2jl674ftrk1
            references public.revinfo,
    revtype     smallint,
    is_moveable boolean,
    id          bigint  not null,
    name        varchar(255),
    primary key (rev, id)
);

alter table public.asset_type_aud
    owner to postgres;

create table public.asset_type_closure_aud
(
    rev       integer not null
        constraint fkbis58oem3f8o5w9bjtbx036d4
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.asset_type_closure_aud
    owner to postgres;

create table public.calendar_aud
(
    rev           integer not null
        constraint fksbaab8dde465qp18cyg5v1nud
            references public.revinfo,
    revtype       smallint,
    owner_role_id bigint,
    id            uuid    not null,
    primary key (rev, id)
);

alter table public.calendar_aud
    owner to postgres;

create table public.carousel_aud
(
    rev                 integer not null
        constraint fkbqkfvpod1kkow10rgybqbg0j6
            references public.revinfo,
    revtype             smallint,
    carousel_ordinal    integer,
    work_schema_node_id bigint,
    carousel_group_id   uuid,
    id                  uuid    not null,
    name                varchar(255),
    primary key (rev, id)
);

alter table public.carousel_aud
    owner to postgres;

create table public.carousel_group_aud
(
    rev                 integer not null
        constraint fkj5v3du6g50ts7neramfie4x7k
            references public.revinfo,
    revtype             smallint,
    knowledge_level_id  bigint,
    work_schema_node_id bigint,
    id                  uuid    not null,
    name                varchar(255),
    primary key (rev, id)
);

alter table public.carousel_group_aud
    owner to postgres;

create table public.carousel_group_option_aud
(
    rev                           integer not null
        constraint fk7uh59jda424j8barsyjaw2gcc
            references public.revinfo,
    revtype                       smallint,
    id                            bigint  not null,
    carousel_group_id             uuid,
    work_project_series_schema_id uuid,
    primary key (rev, id)
);

alter table public.carousel_group_option_aud
    owner to postgres;

create table public.carousel_option_aud
(
    rev                        integer not null
        constraint fksb4eegipikm5exdvu0kxc3nde
            references public.revinfo,
    revtype                    smallint,
    id                         bigint  not null,
    work_schema_node_id        bigint,
    carousel_id                uuid,
    workprojectseriesschema_id uuid,
    primary key (rev, id)
);

alter table public.carousel_option_aud
    owner to postgres;

create table public.carousel_order_aud
(
    rev               integer not null
        constraint fkda16jwxmgpi84fjlqfjl3n9qo
            references public.revinfo,
    revtype           smallint,
    user_role_id      bigint,
    carousel_group_id uuid,
    id                uuid    not null,
    primary key (rev, id)
);

alter table public.carousel_order_aud
    owner to postgres;

create table public.carousel_order_item_aud
(
    rev                           integer not null
        constraint fks55wrjv2tdw3sxds0ssv554dj
            references public.revinfo,
    revtype                       smallint,
    active                        boolean,
    preference_position           integer,
    assigned_carousel_option_id   bigint,
    id                            bigint  not null,
    carousel_order_id             uuid,
    work_project_series_schema_id uuid,
    primary key (rev, id)
);

alter table public.carousel_order_item_aud
    owner to postgres;

create table public.cycle_aud
(
    rev                integer not null
        constraint fknrnj8majvutc01w7rsqyl4eds
            references public.revinfo,
    revtype            smallint,
    cycledayzero       smallint
        constraint cycle_aud_cycledayzero_check
            check ((cycledayzero >= 0) AND (cycledayzero <= 6)),
    cyclelengthinweeks integer,
    max_group_size     integer,
    id                 bigint  not null,
    primary key (rev, id)
);

alter table public.cycle_aud
    owner to postgres;

create table public.cycle_layer_aud
(
    rev      integer not null
        constraint fklwmbgb4c5ij9w9tcvjvdfng1j
            references public.revinfo,
    revtype  smallint,
    cycle_id bigint,
    id       bigint  not null,
    primary key (rev, id)
);

alter table public.cycle_layer_aud
    owner to postgres;

create table public.cycle_layer_item_aud
(
    rev                    integer not null
        constraint fkpehk720v7mdna3vowjpyv2ffh
            references public.revinfo,
    revtype                smallint,
    cycle_layer_id         bigint,
    id                     bigint  not null,
    cycle_subspan_group_id uuid,
    primary key (rev, id)
);

alter table public.cycle_layer_item_aud
    owner to postgres;

create table public.cycle_subspan_aud
(
    rev                    integer not null
        constraint fkf0bstnricugq9cjham9keyv7e
            references public.revinfo,
    revtype                smallint,
    zero_indexed_cycle_day integer,
    cycle_id               bigint,
    id                     bigint  not null,
    timespan_id            bigint,
    name                   varchar(255),
    primary key (rev, id)
);

alter table public.cycle_subspan_aud
    owner to postgres;

create table public.cycle_subspan_group_aud
(
    rev     integer not null
        constraint fk2cjooi96sgelfww06evjx1o8k
            references public.revinfo,
    revtype smallint,
    size    integer,
    id      uuid    not null,
    primary key (rev, id)
);

alter table public.cycle_subspan_group_aud
    owner to postgres;

create table public.cycle_subspan_join_aud
(
    rev                    integer not null
        constraint fkqee0jbd49etaljqyvun8md8lm
            references public.revinfo,
    revtype                smallint,
    join_ordinal           integer,
    cycle_subspan_id       bigint,
    id                     bigint  not null,
    cycle_subspan_group_id uuid,
    primary key (rev, id)
);

alter table public.cycle_subspan_join_aud
    owner to postgres;

create table public.delivery_allocation_aud
(
    rev                           integer not null
        constraint fk11lnr889qsym3kc2aop8u8xg7
            references public.revinfo,
    revtype                       smallint,
    count                         integer,
    size                          integer,
    id                            bigint  not null,
    work_project_series_schema_id uuid,
    primary key (rev, id)
);

alter table public.delivery_allocation_aud
    owner to postgres;

create table public.event_attendance_aud
(
    rev      integer not null
        constraint fkncvguw6kx7lgmtv3ps53cq7et
            references public.revinfo,
    revtype  smallint,
    id       bigint  not null,
    party_id bigint,
    event_id uuid,
    primary key (rev, id)
);

alter table public.event_attendance_aud
    owner to postgres;

create table public.event_aud
(
    rev             integer not null
        constraint fkrrfosb98ci84vcs4b4qj5jl9a
            references public.revinfo,
    revtype         smallint,
    creation_time   timestamp(6),
    eventend        timestamp(6),
    eventstart      timestamp(6),
    event_reason_id bigint,
    schedule_id     bigint,
    calendar_id     uuid,
    id              uuid    not null,
    description     varchar(255),
    name            varchar(255),
    primary key (rev, id)
);

alter table public.event_aud
    owner to postgres;

create table public.event_reason_aud
(
    rev     integer not null
        constraint fk2g8s4ufqcxulnb53q5hxjeipx
            references public.revinfo,
    revtype smallint,
    reason  char    not null,
    id      bigint  not null,
    primary key (rev, id)
);

alter table public.event_reason_aud
    owner to postgres;

create table public.organization_relationship_aud
(
    rev       integer not null
        constraint fkc7cv2p8n1r4mvt8e6yo6wv0ub
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.organization_relationship_aud
    owner to postgres;

create table public.party_aud
(
    rev         integer not null
        constraint fkkjhflecfqhl2k28wuognn8h5p
            references public.revinfo,
    revtype     smallint,
    dateofbirth date,
    id          bigint  not null,
    primary key (rev, id)
);

alter table public.party_aud
    owner to postgres;

create table public.organization_aud
(
    rev  integer not null,
    id   bigint  not null,
    name varchar(255),
    primary key (rev, id),
    constraint fk1tyi8vdrt75tj8r2ij5v6sbg3
        foreign key (rev, id) references public.party_aud
);

alter table public.organization_aud
    owner to postgres;

create table public.party_graph_node_aud
(
    rev      integer not null
        constraint fkod3bkrgftht1sevkrxwihq2t3
            references public.revinfo,
    revtype  smallint,
    id       bigint  not null,
    party_id bigint,
    primary key (rev, id)
);

alter table public.party_graph_node_aud
    owner to postgres;

create table public.party_relationship_aud
(
    rev       integer not null
        constraint fkb1fnd4b3224ivw3ppmno15u48
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    name      varchar(255),
    primary key (rev, id)
);

alter table public.party_relationship_aud
    owner to postgres;

create table public.party_role_relationship_aud
(
    rev                        integer not null
        constraint fkjwjfrkifx588trgyj3g1bv4xk
            references public.revinfo,
    revtype                    smallint,
    fromdate                   timestamp(6),
    from_party_role            bigint,
    party_role_relationship_id bigint  not null,
    service_product_type       bigint,
    thrudate                   timestamp(6),
    to_party_role              bigint,
    name                       varchar(255),
    primary key (rev, party_role_relationship_id)
);

alter table public.party_role_relationship_aud
    owner to postgres;

create table public.person_aud
(
    rev                            integer not null,
    id                             bigint  not null,
    person_name_splitting_strategy varchar(255)
        constraint person_aud_person_name_splitting_strategy_check
            check ((person_name_splitting_strategy)::text = ANY
                   ((ARRAY ['FAMILY_NAME_FIRST_PERSONAL_NAME_SECOND'::character varying, 'PERSONAL_NAME_FIRST_FAMILY_NAME_LAST'::character varying])::text[])),
    primary key (rev, id),
    constraint fkf1vpj1l6s17wdjy5wj0txbwl3
        foreign key (rev, id) references public.party_aud
);

alter table public.person_aud
    owner to postgres;

create table public.person_name_aud
(
    rev     integer not null
        constraint fk5oea5un8qhlq8loifu36m8i1v
            references public.revinfo,
    revtype smallint,
    id      bigint  not null,
    value   varchar(255),
    primary key (rev, id)
);

alter table public.person_name_aud
    owner to postgres;

create table public.person_name_join_aud
(
    rev            integer not null
        constraint fk11pmu2krxuat4smf7x7yrpjqw
            references public.revinfo,
    revtype        smallint,
    name_ordinal   smallint,
    id             bigint  not null,
    person_id      bigint,
    person_name_id bigint,
    primary key (rev, id)
);

alter table public.person_name_join_aud
    owner to postgres;

create table public.provider_role_type_aud
(
    rev     integer not null
        constraint fkf4d71a4t6anc8488lpyut9brv
            references public.revinfo,
    revtype smallint,
    id      bigint  not null,
    name    varchar(255),
    primary key (rev, id)
);

alter table public.provider_role_type_aud
    owner to postgres;

create table public.provider_role_type_closure_aud
(
    rev       integer not null
        constraint fkjqcj17em4bt6sd0qts7po2kjl
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.provider_role_type_closure_aud
    owner to postgres;

create table public.provider_role_type_work_task_type_suitability_aud
(
    rev                   integer not null
        constraint fkq7qj8e9gbhporwoykk1bmrabm
            references public.revinfo,
    revtype               smallint,
    rating                real,
    id                    bigint  not null,
    party_id              bigint,
    provider_role_type_id bigint,
    work_task_type_id     bigint,
    primary key (rev, id)
);

alter table public.provider_role_type_work_task_type_suitability_aud
    owner to postgres;

create table public.resource_requirement_item_aud
(
    rev                                    integer not null
        constraint fk4juowbbkl467s8b8gtw3v0ikg
            references public.revinfo,
    revtype                                smallint,
    number_required                        integer,
    asset_role_type_id                     bigint,
    id                                     bigint  not null,
    provider_role_type_id                  bigint,
    work_task_type_resource_requirement_id bigint,
    primary key (rev, id)
);

alter table public.resource_requirement_item_aud
    owner to postgres;

create table public.role
(
    color_code varchar(6),
    id         bigint not null
        primary key,
    startdate  timestamp(6),
    thrudate   timestamp(6),
    name       varchar(255)
);

alter table public.role
    owner to postgres;

create table public.calendar
(
    owner_role_id bigint
        constraint fkm56ta0y0ajie98unbkahpl5rq
            references public.role,
    id            uuid not null
        primary key
);

alter table public.calendar
    owner to postgres;

create table public.role_aud
(
    rev        integer not null
        constraint fkq02270329rrba8msuv461km7h
            references public.revinfo,
    revtype    smallint,
    color_code varchar(6),
    id         bigint  not null,
    startdate  timestamp(6),
    thrudate   timestamp(6),
    name       varchar(255),
    primary key (rev, id)
);

alter table public.role_aud
    owner to postgres;

create table public.provider_role_aud
(
    rev                  integer not null,
    maximum_weekly_hours real,
    id                   bigint  not null,
    knowledge_domain_id  bigint,
    party_id             bigint,
    type_id              bigint,
    primary key (rev, id),
    constraint fke2fwpi1atutfukd3jt3dw18q7
        foreign key (rev, id) references public.role_aud
);

alter table public.provider_role_aud
    owner to postgres;

create table public.role_availability_aud
(
    rev                    integer not null
        constraint fkk502yhtxvp8qxq00kx16y881g
            references public.revinfo,
    revtype                smallint,
    availabilitycode       smallint
        constraint role_availability_aud_availabilitycode_check
            check ((availabilitycode >= 0) AND (availabilitycode <= 3)),
    cycle_subspan_id       bigint,
    id                     bigint  not null,
    party_id               bigint,
    provider_party_role_id bigint,
    primary key (rev, id)
);

alter table public.role_availability_aud
    owner to postgres;

create table public.schedule
(
    active             boolean      not null,
    creation_date_time timestamp(6) not null,
    cycle_id           bigint       not null
        constraint fkfexnjsmne6w7gn0nucc4iqtx2
            references public.cycle,
    from_date          timestamp(6),
    id                 bigint       not null
        primary key,
    thru_date          timestamp(6),
    status             varchar(255) not null
        constraint schedule_status_check
            check ((status)::text = ANY
                   ((ARRAY ['PENDING'::character varying, 'PASS'::character varying, 'FAIL'::character varying])::text[]))
);

alter table public.schedule
    owner to postgres;

create table public.build_metric
(
    total_auctions integer      not null,
    schedule_id    bigint       not null
        unique
        constraint fk1s4njuiw81n6ur0pa7po38xbl
            references public.schedule,
    id             uuid         not null
        primary key,
    final_state    varchar(255) not null
        constraint build_metric_final_state_check
            check ((final_state)::text = ANY
                   ((ARRAY ['INITIALISED'::character varying, 'READY_TO_CALL'::character varying, 'SUCCESS'::character varying, 'FAILURE'::character varying, 'TREE_FAILURE'::character varying, 'COMPLETE_NULL'::character varying])::text[]))
);

alter table public.build_metric
    owner to postgres;

create table public.event
(
    creation_time   timestamp(6) not null,
    eventend        timestamp(6),
    eventstart      timestamp(6),
    event_reason_id bigint
        constraint fke3xt2it3915yyxawy2iss1u2r
            references public.event_reason,
    schedule_id     bigint
        constraint fkojc0u9gj7otwthfuodgbvgguk
            references public.schedule,
    calendar_id     uuid         not null
        constraint fkedxgrsrumlvakiec6fag0js7x
            references public.calendar,
    id              uuid         not null
        primary key,
    name            varchar(255),
    description     oid
);

alter table public.event
    owner to postgres;

create table public.event_attendance
(
    id       bigint not null
        primary key,
    party_id bigint not null
        constraint fk660v9btd0us2k4jftb76yti75
            references public.party,
    event_id uuid   not null
        constraint fk5lbaba092ogjeodk1ill2dx2c
            references public.event,
    constraint uc_event_attendance
        unique (party_id, event_id)
);

alter table public.event_attendance
    owner to postgres;

create table public.queue_tree_node
(
    degree_of_nesting integer not null,
    failure_count     integer,
    node_number       integer not null,
    success_count     integer,
    task_size         integer not null,
    build_metric_id   uuid    not null
        constraint fk7eeeihyr50p5i4a4ctxp339n8
            references public.build_metric,
    id                uuid    not null
        primary key,
    constraint uc_queue_tree_node_node_number
        unique (node_number, build_metric_id)
);

alter table public.queue_tree_node
    owner to postgres;

create table public.schedule_aud
(
    rev                integer not null
        constraint fkb4kd92pp77djv7467du29s2mg
            references public.revinfo,
    revtype            smallint,
    active             boolean,
    creation_date_time timestamp(6),
    cycle_id           bigint,
    from_date          timestamp(6),
    id                 bigint  not null,
    thru_date          timestamp(6),
    status             varchar(255)
        constraint schedule_aud_status_check
            check ((status)::text = ANY
                   ((ARRAY ['PENDING'::character varying, 'PASS'::character varying, 'FAIL'::character varying])::text[])),
    primary key (rev, id)
);

alter table public.schedule_aud
    owner to postgres;

create table public.service_category
(
    id                        bigint not null
        primary key,
    knowledgedomaindescriptor varchar(255),
    knowledgeleveldescriptor  varchar(255),
    name                      varchar(255)
        unique
);

alter table public.service_category
    owner to postgres;

create table public.knowledge_domain
(
    id                  bigint not null
        primary key,
    service_category_id bigint
        constraint fkn0g5vje0ercqkek5px85qb13i
            references public.service_category,
    name                varchar(255),
    constraint uc_knowledgedomain
        unique (service_category_id, name)
);

alter table public.knowledge_domain
    owner to postgres;

create table public.knowledge_level
(
    level_ordinal       integer not null,
    id                  bigint  not null
        primary key,
    service_category_id bigint
        constraint fkfqclim6up7d9rn5rjl0sg4wco
            references public.service_category,
    name                varchar(255)
        unique
        constraint ukfrdkhw4yw341akfjh82hfbt8u
            unique,
    constraint uc_knowledge_level
        unique (level_ordinal, service_category_id)
);

alter table public.knowledge_level
    owner to postgres;

create table public.carousel_group
(
    knowledge_level_id  bigint
        constraint fka57kfmig0dilljajk38elm464
            references public.knowledge_level,
    work_schema_node_id bigint
        unique,
    id                  uuid not null
        primary key,
    name                varchar(255)
        unique
);

alter table public.carousel_group
    owner to postgres;

alter table public.carousel
    add constraint fk32vc0nkxf2k2cnohx0e7uk23o
        foreign key (carousel_group_id) references public.carousel_group;

create table public.provider_role
(
    maximum_weekly_hours real   not null,
    id                   bigint not null
        primary key
        constraint fk6vmpo2ytyh735pckfgw2svl60
            references public.role,
    knowledge_domain_id  bigint
        constraint fk6kjh4h1gb166yyiss0j6mbqkx
            references public.knowledge_domain,
    party_id             bigint not null
        constraint fk5vxvded6ms8k9fri0rbmu8itk
            references public.party,
    type_id              bigint
        constraint fke9r5f2w32gmso7ssjf51suaxp
            references public.provider_role_type
);

alter table public.provider_role
    owner to postgres;

create table public.static_delivery_allocation_aud
(
    rev                    integer not null
        constraint fkldpkvg0pgb6eo2ay9iqpvlthc
            references public.revinfo,
    revtype                smallint,
    cycle_id               bigint,
    delivery_allocation_id bigint,
    id                     bigint  not null,
    primary key (rev, id)
);

alter table public.static_delivery_allocation_aud
    owner to postgres;

create table public.static_delivery_allocation_item_aud
(
    rev                           integer not null
        constraint fk567753v2gomis0q4j1lc86djt
            references public.revinfo,
    revtype                       smallint,
    id                            bigint  not null,
    static_delivery_allocation_id bigint,
    cycle_subspan_group_id        uuid,
    primary key (rev, id)
);

alter table public.static_delivery_allocation_item_aud
    owner to postgres;

create table public.task_sequence_schema
(
    id          bigint not null
        primary key,
    name        varchar(36)
        unique,
    description varchar(255)
);

alter table public.task_sequence_schema
    owner to postgres;

create table public.sequence_schema_collection_item
(
    id                         bigint not null
        primary key,
    task_sequence_schema_id    bigint not null
        constraint fk9tcv0k6sdwk0qa1gvducqmhc7
            references public.task_sequence_schema,
    work_project_collection_id bigint
        constraint fk47nna1ss18hqace1tpt4uruv
            references public.work_project_collection
);

alter table public.sequence_schema_collection_item
    owner to postgres;

create table public.task_sequence_schema_aud
(
    rev         integer not null
        constraint fknsjbmb5heg63w6vv1peh5vs9a
            references public.revinfo,
    revtype     smallint,
    id          bigint  not null,
    name        varchar(36),
    description varchar(255),
    primary key (rev, id)
);

alter table public.task_sequence_schema_aud
    owner to postgres;

create table public.task_sequence_schema_item_aud
(
    rev                     integer not null
        constraint fkqex33exearcsq0sm5mvcc1rmh
            references public.revinfo,
    revtype                 smallint,
    sequence_position       integer,
    id                      bigint  not null,
    task_sequence_schema_id bigint,
    work_task_type_id       bigint,
    primary key (rev, id)
);

alter table public.task_sequence_schema_item_aud
    owner to postgres;

create table public.task_type_classification
(
    cycle_subspan_total   integer,
    feasibility_report_id bigint       not null
        constraint fktbtdroa6eokg6isb4ydy7og8q
            references public.feasibility_report,
    id                    bigint       not null
        primary key,
    name                  varchar(50),
    classification_type   varchar(255) not null
        constraint task_type_classification_classification_type_check
            check ((classification_type)::text = ANY
                   ((ARRAY ['WORK_TASK_TYPE_TO_ASSET'::character varying, 'WORK_TASK_TYPE_TO_PARTY'::character varying, 'PARTY_TO_WORK_TASK_TYPE'::character varying, 'ASSET_TO_WORK_TASK_TYPE'::character varying])::text[]))
);

alter table public.task_type_classification
    owner to postgres;

create table public.asset_classification_item
(
    asset_id                    bigint not null
        constraint fkluftgw5nv7ee26743d4cgii6g
            references public.asset,
    id                          bigint not null
        primary key,
    task_type_classification_id bigint not null
        constraint fkrcqacfrib117u09s4h44e7rmd
            references public.task_type_classification
);

alter table public.asset_classification_item
    owner to postgres;

create table public.provider_role_type_classification_item
(
    id                          bigint not null
        primary key,
    party_id                    bigint not null
        constraint fkb5p7ggveirp8fskuto38tlipv
            references public.party,
    task_type_classification_id bigint not null
        constraint fk1qnei2v2xwr3j1osnid96ccwk
            references public.task_type_classification
);

alter table public.provider_role_type_classification_item
    owner to postgres;

create table public.task_type_classification_feasibility
(
    feasibility_report_id            bigint not null
        constraint fk8il9wue00syim8bw1rxg2e70r
            references public.feasibility_report,
    id                               bigint not null
        primary key,
    root_task_type_classification_id bigint not null
        constraint fkd4ju1v5augjg03h7i85smihxy
            references public.task_type_classification
);

alter table public.task_type_classification_feasibility
    owner to postgres;

create table public.bandwidth_feasibility_layer
(
    layer_ordinal                           integer not null,
    id                                      bigint  not null
        primary key,
    task_type_classification_feasibility_id bigint  not null
        constraint fk21xicn4t3853uppl9xp1h0wmf
            references public.task_type_classification_feasibility,
    constraint uc_bandwidth_feasibility_layer
        unique (task_type_classification_feasibility_id, layer_ordinal)
);

alter table public.bandwidth_feasibility_layer
    owner to postgres;

create table public.bandwidth_feasibility_layer_item
(
    bandwidth_feasibility_layer_id bigint not null
        constraint fktk9x6ixxq5eifwc90jvncmgao
            references public.bandwidth_feasibility_layer,
    id                             bigint not null
        primary key,
    task_type_classification_id    bigint
        constraint fk44bwwskcl6x9fws36er6agwij
            references public.task_type_classification
);

alter table public.bandwidth_feasibility_layer_item
    owner to postgres;

create table public.time_division
(
    instant time(6)
        constraint uc_time_division_instant
            unique,
    id      bigserial
        primary key
);

alter table public.time_division
    owner to postgres;

create table public.time_division_aud
(
    rev     integer not null
        constraint fkkbfbcbbhtcg79y4eatdttnhcp
            references public.revinfo,
    revtype smallint,
    instant time(6),
    id      bigint  not null,
    primary key (rev, id)
);

alter table public.time_division_aud
    owner to postgres;

create table public.time_span
(
    end_time_division_id   bigint
        constraint fk9hrv0atkebwmrjja59tol25fm
            references public.time_division,
    id                     bigint not null
        primary key,
    start_time_division_id bigint
        constraint fk1nx1kojf2pqixq1utoqvkj56i
            references public.time_division,
    name                   varchar(255),
    constraint uc_timespan_start_time_id
        unique (start_time_division_id, end_time_division_id)
);

alter table public.time_span
    owner to postgres;

create table public.cycle_subspan
(
    zero_indexed_cycle_day integer not null,
    cycle_id               bigint
        constraint fkc8vyw6g7w8jkf8asn1hoogk7h
            references public.cycle,
    id                     bigint  not null
        primary key,
    timespan_id            bigint  not null
        constraint fk3sxrynp3k8flbc7pkot7jb8wm
            references public.time_span,
    name                   varchar(255),
    constraint uc_cycle_subspan_time_span_id
        unique (timespan_id, zero_indexed_cycle_day, cycle_id)
);

alter table public.cycle_subspan
    owner to postgres;

create table public.cycle_subspan_join
(
    join_ordinal           integer not null,
    cycle_subspan_id       bigint  not null
        constraint fkr9x9w4lirt5wxewvybd5tmdtd
            references public.cycle_subspan,
    id                     bigint  not null
        primary key,
    cycle_subspan_group_id uuid    not null
        constraint fkf27uc3vvu7v3m7vusra4bn3oi
            references public.cycle_subspan_group,
    constraint uc_cycle_subspan_join
        unique (cycle_subspan_id, cycle_subspan_group_id)
);

alter table public.cycle_subspan_join
    owner to postgres;

create table public.role_availability
(
    availabilitycode       smallint
        constraint role_availability_availabilitycode_check
            check ((availabilitycode >= 0) AND (availabilitycode <= 3)),
    cycle_subspan_id       bigint not null
        constraint fktj8nswtl5a9vuy8j0nojmnkve
            references public.cycle_subspan,
    id                     bigint not null
        primary key,
    party_id               bigint not null
        constraint fk8v7vx9mu1nu99en04ikb457mr
            references public.party,
    provider_party_role_id bigint not null
        constraint fkh5qf0pciu1s2xm61dpbrqjpe2
            references public.provider_role,
    constraint uc_provider_availability
        unique (party_id, cycle_subspan_id)
);

alter table public.role_availability
    owner to postgres;

create table public.time_span_aud
(
    rev                    integer not null
        constraint fknn3w104rpd6q7moxobinoon5n
            references public.revinfo,
    revtype                smallint,
    end_time_division_id   bigint,
    id                     bigint  not null,
    start_time_division_id bigint,
    name                   varchar(255),
    primary key (rev, id)
);

alter table public.time_span_aud
    owner to postgres;

create table public.user_role_aud
(
    rev                 integer not null,
    id                  bigint  not null,
    party_id            bigint,
    service_category_id bigint,
    user_role_type_id   bigint,
    primary key (rev, id),
    constraint fkf5e6fmiml7m5204ldo43cmag7
        foreign key (rev, id) references public.role_aud
);

alter table public.user_role_aud
    owner to postgres;

create table public.user_role_type
(
    id   bigint       not null
        primary key,
    name varchar(255) not null
        unique
);

alter table public.user_role_type
    owner to postgres;

create table public.user_role
(
    id                  bigint not null
        primary key
        constraint fk8cvi1qb0hkga7suu4edxawwau
            references public.role,
    party_id            bigint
        constraint fkb8wkpxc7n0nnjrpp845sc0u4e
            references public.party,
    service_category_id bigint not null
        constraint fkjh3rj8e3n5t6vi5n06paxnu8w
            references public.service_category,
    user_role_type_id   bigint
        constraint fkhu4a3dfodlpwpl8griotuej6
            references public.user_role_type
);

alter table public.user_role
    owner to postgres;

create table public.carousel_order
(
    user_role_id      bigint
        constraint uc_id
            unique
        constraint fkag2m882x6cuf9le2sy0vvd4ug
            references public.user_role,
    carousel_group_id uuid
        constraint fks2otwpyba03l3d9848h0k0j6d
            references public.carousel_group,
    id                uuid not null
        primary key,
    constraint uc_carouselorder
        unique (carousel_group_id, user_role_id)
);

alter table public.carousel_order
    owner to postgres;

create table public.user_role_type_aud
(
    rev     integer not null
        constraint fkdlh4dcsnkday6afsvpp5i93ed
            references public.revinfo,
    revtype smallint,
    id      bigint  not null,
    name    varchar(255),
    primary key (rev, id)
);

alter table public.user_role_type_aud
    owner to postgres;

create table public.user_role_type_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fko3iuh4ux7rnhw89y595ykc9gd
            references public.user_role_type,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fkdic0dsvtwe3f66g12ogoj0o4g
            references public.user_role_type
);

alter table public.user_role_type_closure
    owner to postgres;

create table public.user_role_type_closure_aud
(
    rev       integer not null
        constraint fk47uhdoacd06mqynus23rtcig3
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.user_role_type_closure_aud
    owner to postgres;

create table public.work_project
(
    id    bigint not null
        primary key,
    name  varchar(255),
    notes oid
);

alter table public.work_project
    owner to postgres;

create table public.work_project_aud
(
    rev     integer not null
        constraint fkgcntpgkvpcnf2rcgq0ybyk1he
            references public.revinfo,
    revtype smallint,
    id      bigint  not null,
    name    varchar(255),
    notes   varchar(255),
    primary key (rev, id)
);

alter table public.work_project_aud
    owner to postgres;

create table public.work_project_series_assignment_aud
(
    rev             integer not null
        constraint fkmnk5wkel92yh6y1jn2og53qak
            references public.revinfo,
    revtype         smallint,
    id              bigint  not null,
    organization_id bigint,
    source_node_id  bigint,
    primary key (rev, id)
);

alter table public.work_project_series_assignment_aud
    owner to postgres;

create table public.work_project_series_aud
(
    rev                               integer not null
        constraint fkqihq0b3ejihewvyh4xvmhgc1l
            references public.revinfo,
    revtype                           smallint,
    completedstatus                   boolean,
    schedule_id                       bigint,
    work_project_series_assignment_id bigint,
    id                                uuid    not null,
    work_project_series_schema        uuid,
    primary key (rev, id)
);

alter table public.work_project_series_aud
    owner to postgres;

create table public.work_project_series_enrollment_aud
(
    rev                    integer not null
        constraint fknnxiq5mimuqbmy39msv29a834
            references public.revinfo,
    revtype                smallint,
    from_date              date,
    thru_date              date,
    id                     bigint  not null,
    user_party_role_id     bigint,
    work_project_series_id uuid,
    primary key (rev, id)
);

alter table public.work_project_series_enrollment_aud
    owner to postgres;

create table public.work_project_series_metric_aud
(
    rev                    integer not null
        constraint fkf2mwmfu37fnvtjvlw37pyik2d
            references public.revinfo,
    revtype                smallint,
    finite_cost_count      integer,
    infinity_cost_count    integer,
    id                     bigint  not null,
    cycle_subspan_group_id uuid,
    work_project_series_id uuid,
    primary key (rev, id)
);

alter table public.work_project_series_metric_aud
    owner to postgres;

create table public.work_project_series_node_link_aud
(
    rev                           integer not null
        constraint fk9cy69swjfoam470ha63x4qg08
            references public.revinfo,
    revtype                       smallint,
    id                            bigint  not null,
    outcome_id                    uuid,
    work_project_series_id        uuid,
    work_project_series_to_string varchar(255),
    primary key (rev, id)
);

alter table public.work_project_series_node_link_aud
    owner to postgres;

create table public.work_project_series_schema_aud
(
    rev                    integer not null
        constraint fkos424s3rt8ejbdjj607s8bl98
            references public.revinfo,
    revtype                smallint,
    user_to_provider_ratio real,
    work_project_bandwidth integer,
    work_task_type_id      bigint,
    id                     uuid    not null,
    name                   varchar(255),
    primary key (rev, id)
);

alter table public.work_project_series_schema_aud
    owner to postgres;

create table public.work_schema_closure_aud
(
    rev       integer not null
        constraint fkk1k2qvk4d425agiqpby441ub9
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child_id  bigint,
    id        bigint  not null,
    parent_id bigint,
    primary key (rev, id)
);

alter table public.work_schema_closure_aud
    owner to postgres;

create table public.work_schema_node_assignment_aud
(
    rev                 integer not null
        constraint fkbcejjf0rf7rg7wl11nbhqh3g0
            references public.revinfo,
    revtype             smallint,
    id                  bigint  not null,
    organization_id     bigint,
    work_schema_node_id bigint,
    primary key (rev, id)
);

alter table public.work_schema_node_assignment_aud
    owner to postgres;

create table public.work_schema_node_aud
(
    rev                           integer not null
        constraint fkcxse1lkfcuikkaj7nqdp9vpsd
            references public.revinfo,
    revtype                       smallint,
    allow_bundle                  boolean,
    dominance_factor              real,
    prefer_carousel               boolean,
    priority                      real,
    carousel_option_id            bigint,
    id                            bigint  not null,
    carousel_group_id             uuid,
    carousel_id                   uuid,
    work_project_series_schema_id uuid,
    name                          varchar(50),
    primary key (rev, id)
);

alter table public.work_schema_node_aud
    owner to postgres;

create table public.work_task_aud
(
    rev                   integer not null,
    commissioning_user_id bigint,
    completed_date        timestamp(6),
    created_date          timestamp(6),
    due_date              timestamp(6),
    id                    bigint  not null,
    type_id               bigint,
    work_project_id       bigint,
    notes                 varchar(255),
    primary key (rev, id),
    constraint fkfpufovmcc7uk1xu1hfjd63lf3
        foreign key (rev, id) references public.event_reason_aud
);

alter table public.work_task_aud
    owner to postgres;

create table public.work_task_series_aud
(
    rev                    integer not null
        constraint fkfdj7kerry7dn4dw6qfhm4qeb8
            references public.revinfo,
    revtype                smallint,
    id                     bigint  not null,
    provider_party_role_id bigint,
    work_task_type_id      bigint,
    cycle_subspan_group_id uuid,
    work_project_series_id uuid,
    primary key (rev, id)
);

alter table public.work_task_series_aud
    owner to postgres;

create table public.work_task_series_unit_aud
(
    rev                 integer not null
        constraint fklank1gnaumeyjwd755hns733y
            references public.revinfo,
    revtype             smallint,
    cycle_subspan_id    bigint,
    id                  bigint  not null,
    party_id            bigint,
    schedule_id         bigint,
    work_task_series_id bigint,
    primary key (rev, id)
);

alter table public.work_task_series_unit_aud
    owner to postgres;

create table public.work_task_series_unit_enrollment_aud
(
    rev                               integer not null
        constraint fk7jrjycmysp8wq8ggdlxjtm749
            references public.revinfo,
    revtype                           smallint,
    cycle_subspan_id                  bigint,
    id                                bigint  not null,
    party_id                          bigint,
    schedule_id                       bigint,
    user_role_id                      bigint,
    work_project_series_enrollment_id bigint,
    primary key (rev, id)
);

alter table public.work_task_series_unit_enrollment_aud
    owner to postgres;

create table public.work_task_type_aud
(
    rev                                    integer not null
        constraint fkdn7pgp1l0gwwhpo0c6bsrgwbj
            references public.revinfo,
    revtype                                smallint,
    duration_in_cycle_subspans             integer,
    duration_in_minutes                    integer,
    short_code                             varchar(2),
    id                                     bigint  not null,
    work_task_type_resource_requirement_id bigint,
    name                                   varchar(255),
    primary key (rev, id)
);

alter table public.work_task_type_aud
    owner to postgres;

create table public.work_task_type_closure_aud
(
    rev       integer not null
        constraint fkh8gcxekctp5nnfgn9ta1v8c1a
            references public.revinfo,
    revtype   smallint,
    depth     integer,
    weighting real,
    child     bigint,
    id        bigint  not null,
    parent    bigint,
    primary key (rev, id)
);

alter table public.work_task_type_closure_aud
    owner to postgres;

create table public.work_task_type_cycle_layer_exclusion_aud
(
    rev               integer not null
        constraint fk6cw48ofmp7l5cgfwcmvasvjy8
            references public.revinfo,
    revtype           smallint,
    cycle_layer_id    bigint,
    id                bigint  not null,
    work_task_type_id bigint,
    primary key (rev, id)
);

alter table public.work_task_type_cycle_layer_exclusion_aud
    owner to postgres;

create table public.work_task_type_resource_requirement
(
    id bigint not null
        primary key
);

alter table public.work_task_type_resource_requirement
    owner to postgres;

create table public.resource_requirement_item
(
    number_required                        integer not null,
    asset_role_type_id                     bigint
        constraint fk7ibwpel06qtfc9beea5ayjfqn
            references public.asset_role_type,
    id                                     bigint  not null
        primary key,
    provider_role_type_id                  bigint
        constraint fkt23n7p4l3cb79idnyo5slt11n
            references public.provider_role_type,
    work_task_type_resource_requirement_id bigint  not null
        constraint fkm83gh13bmqaw1gn6r0inoltww
            references public.work_task_type_resource_requirement,
    constraint uc_resource_requirement_item_provider
        unique (work_task_type_resource_requirement_id, provider_role_type_id),
    constraint uc_resource_requirement_item_asset
        unique (work_task_type_resource_requirement_id, asset_role_type_id)
);

alter table public.resource_requirement_item
    owner to postgres;

create table public.work_task_type
(
    duration_in_cycle_subspans             integer not null,
    duration_in_minutes                    integer,
    short_code                             varchar(2),
    id                                     bigint  not null
        primary key,
    knowledge_domain_id                    bigint
        constraint fkflvqqbc203n0wcyq6s42tgcwy
            references public.knowledge_domain,
    knowledge_level_id                     bigint
        constraint fks6n5d3ha9w1sbeuufqv323v91
            references public.knowledge_level,
    validation_type_id                     bigint
        constraint fk4wx13qebouwa3servhbd1h0yt
            references public.delivery_validation_type,
    work_task_type_resource_requirement_id bigint
        constraint fkh49tbo7ws0cqp9ft5og19snc8
            references public.work_task_type_resource_requirement,
    name                                   varchar(255)
        unique,
    constraint uc_worktasktype_short_code
        unique (short_code, knowledge_level_id)
);

alter table public.work_task_type
    owner to postgres;

create table public.work_task_type_asset_role_type_requirement
(
    asset_role_type_id bigint not null
        constraint fkk8236kg7la98hi7xfm5xg14i
            references public.asset_role_type,
    id                 bigint not null
        primary key,
    work_task_type_id  bigint not null
        constraint fk6vfm9tspg0je65xie8v5bv9fc
            references public.work_task_type
);

alter table public.work_task_type_asset_role_type_requirement
    owner to postgres;

create table public.asset_role_work_task_suitability
(
    rating             real   not null,
    asset_id           bigint not null
        constraint fkfe8bjydlrqxy19m9hq2q7pqf0
            references public.asset,
    asset_role_type_id bigint not null
        constraint fkjme5r8phvix39sb8u5ge7gak4
            references public.asset_role_type,
    id                 bigint not null
        primary key,
    work_task_type_id  bigint not null
        constraint fklaxtk19vl87ukey5osymw16gl
            references public.work_task_type,
    constraint uc_asset_role_type_work_task_type_suitability
        unique (asset_role_type_id, work_task_type_id, asset_id)
);

alter table public.asset_role_work_task_suitability
    owner to postgres;

create table public.party_role_relationship
(
    fromdate                   timestamp(6),
    from_party_role            bigint
        constraint fkfrwjfkkpkkwp5koooi0mchx0v
            references public.provider_role,
    party_role_relationship_id bigint not null
        primary key,
    service_product_type       bigint
        constraint fk6jgcbc8ns3x7s5glhcsk50pme
            references public.work_task_type,
    thrudate                   timestamp(6),
    to_party_role              bigint
        constraint fka4xnt3q04geeb2c9mnh2b6yxn
            references public.user_role,
    name                       varchar(255),
    constraint party_role_relationship_from_party_role_to_party_role_servi_key
        unique (from_party_role, to_party_role, service_product_type, name),
    constraint ukjorl8bf8xpcvdo485sfjcudxg
        unique (from_party_role, to_party_role, service_product_type, name)
);

alter table public.party_role_relationship
    owner to postgres;

create table public.provider_role_type_work_task_type_suitability
(
    rating                real   not null,
    id                    bigint not null
        primary key,
    party_id              bigint not null
        constraint fkpv668x44etilv7ooad8xj8qxj
            references public.party,
    provider_role_type_id bigint not null
        constraint fkfbbycb2u48hw85gexoyv4jlut
            references public.provider_role_type,
    work_task_type_id     bigint not null
        constraint fkf1ut209shlkdahc1ldibkdx5u
            references public.work_task_type,
    constraint uc_provider_role_type_work_task_type_suitability
        unique (party_id, provider_role_type_id, work_task_type_id)
);

alter table public.provider_role_type_work_task_type_suitability
    owner to postgres;

create table public.task_sequence_schema_item
(
    sequence_position       integer not null,
    id                      bigint  not null
        primary key,
    task_sequence_schema_id bigint  not null
        constraint fk67d7jdwomnxfdwiur1k84o028
            references public.task_sequence_schema,
    work_task_type_id       bigint
        constraint fkppn9811echgu8876or47mi7bw
            references public.work_task_type
);

alter table public.task_sequence_schema_item
    owner to postgres;

create table public.task_type_classification_item
(
    id                          bigint not null
        primary key,
    task_type_classification_id bigint not null
        constraint fka2u997hu9tx7x7b6ncnevt0gw
            references public.task_type_classification,
    work_task_type_id           bigint not null
        constraint fkql3eadpcpqfd6me86ayd5ac7d
            references public.work_task_type,
    constraint uc_task_type_classification_item
        unique (task_type_classification_id, work_task_type_id)
);

alter table public.task_type_classification_item
    owner to postgres;

create table public.work_project_series_schema
(
    user_to_provider_ratio real,
    work_project_bandwidth integer,
    work_task_type_id      bigint not null
        constraint fksmx99ng30kk1l9vjxiw3wbc7i
            references public.work_task_type,
    id                     uuid   not null
        primary key,
    name                   varchar(255)
);

alter table public.work_project_series_schema
    owner to postgres;

create table public.carousel_group_option
(
    id                            bigint not null
        primary key,
    carousel_group_id             uuid   not null
        constraint fk2yfc3n3r6j6y2936bnrw4etw3
            references public.carousel_group,
    work_project_series_schema_id uuid   not null
        constraint fkqm79q5x435bwsg0j5xda1l9iu
            references public.work_project_series_schema,
    constraint uc_carousel_group_option
        unique (carousel_group_id, work_project_series_schema_id)
);

alter table public.carousel_group_option
    owner to postgres;

create table public.carousel_option
(
    id                         bigint not null
        primary key,
    work_schema_node_id        bigint
        unique,
    carousel_id                uuid   not null
        constraint fkq046m4c7nt8sfcmcredwvufi1
            references public.carousel,
    workprojectseriesschema_id uuid   not null
        constraint fkj0bduq0n807s5jjds838ds229
            references public.work_project_series_schema,
    unique (carousel_id, workprojectseriesschema_id),
    constraint ukki4hn81lye8cksyhdcco5eo6s
        unique (carousel_id, workprojectseriesschema_id)
);

alter table public.carousel_option
    owner to postgres;

create table public.carousel_order_item
(
    active                        boolean,
    preference_position           integer,
    assigned_carousel_option_id   bigint
        constraint fkga4n22d5wtm8kjag1ryopgthr
            references public.carousel_option,
    id                            bigint not null
        primary key,
    carousel_order_id             uuid
        constraint fk4gib4rm4sjceiwkqvy3qvkv6l
            references public.carousel_order,
    work_project_series_schema_id uuid
        constraint fk2s0bv3j9ul6l6lxartoubut75
            references public.work_project_series_schema,
    constraint uc_carouselorderitem
        unique (carousel_order_id, work_project_series_schema_id)
);

alter table public.carousel_order_item
    owner to postgres;

create table public.delivery_allocation
(
    count                         integer,
    size                          integer,
    id                            bigint not null
        primary key,
    work_project_series_schema_id uuid   not null
        constraint fkk7q7i8nw77ptauw5fvasfidjf
            references public.work_project_series_schema
);

alter table public.delivery_allocation
    owner to postgres;

create table public.static_delivery_allocation
(
    cycle_id               bigint not null
        constraint fk43j1fybfakpvn5dp4sit41owk
            references public.cycle,
    delivery_allocation_id bigint not null
        constraint fke43nedo0r5i701p52fm29s688
            references public.delivery_allocation,
    id                     bigint not null
        primary key,
    constraint uc_staticdeliveryallocation
        unique (cycle_id, delivery_allocation_id)
);

alter table public.static_delivery_allocation
    owner to postgres;

create table public.static_delivery_allocation_item
(
    id                            bigint not null
        primary key,
    static_delivery_allocation_id bigint not null
        constraint fk8gv24rf55349ikb4s3l8k30mt
            references public.static_delivery_allocation,
    cycle_subspan_group_id        uuid   not null
        constraint fkhfst87qjxch53m7cy5sbofbkd
            references public.cycle_subspan_group,
    constraint uc_staticdeliveryallocationitem
        unique (static_delivery_allocation_id, cycle_subspan_group_id)
);

alter table public.static_delivery_allocation_item
    owner to postgres;

create table public.work_schema_node
(
    allow_bundle                  boolean not null,
    dominance_factor              real    not null,
    prefer_carousel               boolean not null,
    priority                      real    not null,
    carousel_option_id            bigint
        unique
        constraint fkq6dhnri4rshsy9opnptjd4upj
            references public.carousel_option,
    id                            bigint  not null
        primary key,
    knowledge_domain_id           bigint
        constraint fk6vvpgynek3jw659f2rb6kt37x
            references public.knowledge_domain,
    knowledge_level_id            bigint
        constraint fkfh0d27tdu81cju6mbrdk1e2xq
            references public.knowledge_level,
    carousel_group_id             uuid
        unique
        constraint fksgc1uidn82fn34j15y07p2gmp
            references public.carousel_group,
    carousel_id                   uuid
        unique
        constraint fk9u9aoolpd0pf41r24hruulrgw
            references public.carousel,
    work_project_series_schema_id uuid
        constraint fkl2j0frjssim8j4jd3mbit7w6b
            references public.work_project_series_schema,
    name                          varchar(50)
        unique,
    constraint work_schema_node_check
        check (((((work_project_series_schema_id IS NOT NULL))::integer + ((carousel_group_id IS NOT NULL))::integer) +
                ((carousel_id IS NOT NULL))::integer) <= 1),
    constraint work_schema_node_check1
        check (((carousel_option_id IS NOT NULL))::integer <= ((work_project_series_schema_id IS NOT NULL))::integer)
);

alter table public.work_schema_node
    owner to postgres;

alter table public.carousel
    add constraint fkc1vb2lota26c00asnoct8maay
        foreign key (work_schema_node_id) references public.work_schema_node;

alter table public.carousel_group
    add constraint fki9125mkf8m7p94b7r3o3ii16s
        foreign key (work_schema_node_id) references public.work_schema_node;

alter table public.carousel_option
    add constraint fkm9toru2elifqe2abo4m9dekmw
        foreign key (work_schema_node_id) references public.work_schema_node;

create table public.node_cycle_feasibility
(
    cycle_subspan_requirement integer not null,
    feasibility_report_id     bigint  not null
        constraint fk62wjqj4js6bvk2lyboo246x2d
            references public.feasibility_report,
    id                        bigint  not null
        primary key,
    parent_id                 bigint
        constraint fkoyp525bwp867hf6ugonvycl65
            references public.node_cycle_feasibility,
    work_schema_node_id       bigint  not null
        constraint fkbn6s12cmqmkik42gu9ogc7cd2
            references public.work_schema_node,
    constraint uc_node_cycle_feasibility
        unique (work_schema_node_id, feasibility_report_id)
);

alter table public.node_cycle_feasibility
    owner to postgres;

create table public.work_project_series_assignment
(
    id              bigint not null
        primary key,
    organization_id bigint not null
        constraint fkfdwx0ntdsmd87yg1j4erqkki5
            references public.organization,
    source_node_id  bigint not null
        constraint fkg8rmn2yem9r6alldc5aobidn4
            references public.work_schema_node
);

alter table public.work_project_series_assignment
    owner to postgres;

create table public.work_project_series
(
    completedstatus                   boolean not null,
    schedule_id                       bigint  not null
        constraint fkfyspmasb5wabmihdjmbochjet
            references public.schedule,
    work_project_series_assignment_id bigint
        unique
        constraint fknybtgpor5cmjucu8n33ygoyoq
            references public.work_project_series_assignment,
    id                                uuid    not null
        primary key,
    work_project_series_schema        uuid    not null
        constraint fk65djneptpef6t78aqltsdaybw
            references public.work_project_series_schema
);

alter table public.work_project_series
    owner to postgres;

create table public.work_project_series_enrollment
(
    from_date              date,
    thru_date              date,
    id                     bigint not null
        primary key,
    user_party_role_id     bigint not null
        constraint fkcllmt2eqlnxgh9mwoaprj8oe5
            references public.user_role,
    work_project_series_id uuid
        constraint fk6clvlq7wngh7om3y2f2hikeed
            references public.work_project_series
);

alter table public.work_project_series_enrollment
    owner to postgres;

create table public.work_project_series_metric
(
    finite_cost_count      integer not null,
    infinity_cost_count    integer,
    id                     bigint  not null
        primary key,
    build_metric_id        uuid    not null
        constraint fkm6k9k21v48mh7p0vcdm3qr9c4
            references public.build_metric,
    cycle_subspan_group_id uuid    not null
        constraint fkn23v6wm0br2lr8i0aty7ksqwq
            references public.cycle_subspan_group,
    work_project_series_id uuid    not null
        constraint fkoakndyoqa774jmjcwdiwsxvpx
            references public.work_project_series,
    constraint uc_work_project_series_metric
        unique (work_project_series_id, cycle_subspan_group_id)
);

alter table public.work_project_series_metric
    owner to postgres;

create table public.work_project_series_node_link
(
    id                            bigint not null
        primary key,
    outcome_id                    uuid
        constraint fkrsl6v858i8leu66phso55nf6d
            references public.cycle_subspan_group,
    queue_tree_node_id            uuid
        constraint fkt9j7w4iqa6se1gwfedo41pxf
            references public.queue_tree_node,
    work_project_series_id        uuid   not null
        constraint fkgsfx0wimf78qnop7dfbpvi77y
            references public.work_project_series,
    work_project_series_to_string varchar(255),
    constraint uc_work_project_series_node_link
        unique (queue_tree_node_id, work_project_series_id, outcome_id)
);

alter table public.work_project_series_node_link
    owner to postgres;

create table public.work_schema_closure
(
    depth     integer not null,
    weighting real    not null,
    child_id  bigint  not null
        constraint fkkd6l1j4b440b1i6u4yh005dvf
            references public.work_schema_node,
    id        bigint  not null
        primary key,
    parent_id bigint  not null
        constraint fkivtjrb78citf7hkmxm9ge7fyy
            references public.work_schema_node,
    constraint uc_work_schema_closure
        unique (parent_id, child_id),
    constraint uc_work_schema_closure_depth
        unique (depth, child_id)
);

alter table public.work_schema_closure
    owner to postgres;

create table public.work_schema_node_assignment
(
    id                  bigint not null
        primary key,
    organization_id     bigint not null
        unique
        constraint fk4rxo5j1a4lbcx8965wrhqeabs
            references public.organization,
    work_schema_node_id bigint
        constraint fk1civhwjtnclt77f4jltmvgapf
            references public.work_schema_node
);

alter table public.work_schema_node_assignment
    owner to postgres;

create table public.node_assignment_feasibility
(
    cycle_subspan_requirement      integer not null,
    feasibility_report_id          bigint  not null
        constraint fk3fwfcbal8rdlbonw8ghu97x6f
            references public.feasibility_report,
    id                             bigint  not null
        primary key,
    work_schema_node_assignment_id bigint  not null
        constraint fkcxsnt0ilv1ax69l925mi0x8r1
            references public.work_schema_node_assignment
);

alter table public.node_assignment_feasibility
    owner to postgres;

create table public.cycle_subspan_group_snapshot
(
    count                          integer,
    size                           integer,
    feasibility_report_id          bigint
        constraint fktdiq4fi1q17xv6hrtvhatdt3a
            references public.feasibility_report,
    id                             bigint not null
        primary key,
    node_assignment_feasibility_id bigint
        constraint fk29uck0hbs8pfcs1kdbfb2gkpg
            references public.node_assignment_feasibility,
    node_cycle_feasibility_id      bigint
        constraint fk34bah1ap1ssd5aedl3swpn3vf
            references public.node_cycle_feasibility,
    constraint uc_node_cycle_size_constraint
        unique (node_cycle_feasibility_id, size),
    constraint uc_node_assignment_size_constraint
        unique (node_assignment_feasibility_id, size),
    constraint uc_feasibility_report_size_constraint
        unique (feasibility_report_id, size),
    constraint cycle_subspan_group_snapshot_check
        check (((((node_cycle_feasibility_id IS NOT NULL))::integer +
                 ((node_assignment_feasibility_id IS NOT NULL))::integer) +
                ((feasibility_report_id IS NOT NULL))::integer) = 1)
);

alter table public.cycle_subspan_group_snapshot
    owner to postgres;

create table public.work_task
(
    commissioning_user_id bigint       not null
        constraint fkojrme2db3r5rjmbuv1kj4xb8j
            references public.role,
    completed_date        timestamp(6),
    created_date          timestamp(6) not null,
    due_date              timestamp(6) not null,
    id                    bigint       not null
        primary key
        constraint fkktc808n20yblwyaaa1xo1wovf
            references public.event_reason,
    type_id               bigint
        constraint fkfscpbaujvjcj4m0hfegqd8tky
            references public.work_task_type,
    work_project_id       bigint
        constraint fk21wesbhvu091b77mx80xjhufj
            references public.work_project,
    notes                 oid
);

alter table public.work_task
    owner to postgres;

create table public.work_task_series
(
    id                     bigint not null
        primary key,
    provider_party_role_id bigint
        constraint fk39xeu53od8sfofsov7a5vhwkc
            references public.provider_role,
    work_task_type_id      bigint
        constraint fk26xvrxrop6qf7phsbog8rej5b
            references public.work_task_type,
    cycle_subspan_group_id uuid
        constraint fkcic92uyf38k1lgxnkmy2u6bk3
            references public.cycle_subspan_group,
    work_project_series_id uuid
        constraint fk1bev9snpt3subw7vghcvu49y3
            references public.work_project_series,
    constraint work_task_series_work_project_series_id_cycle_subspan_group_key
        unique (work_project_series_id, cycle_subspan_group_id),
    constraint uk2vneqkos5bg8ljs0p41fb6ium
        unique (work_project_series_id, cycle_subspan_group_id)
);

alter table public.work_task_series
    owner to postgres;

create table public.work_task_series_unit
(
    cycle_subspan_id    bigint not null
        constraint fkkmyliyy7dh6txljmaxol91loq
            references public.cycle_subspan,
    id                  bigint not null
        primary key,
    party_id            bigint not null
        constraint fkhndu27vsgdwetvcfhy5hujcdh
            references public.party,
    schedule_id         bigint
        constraint fkm65jd5o9ffb9ek7gcphan7s56
            references public.schedule,
    work_task_series_id bigint not null
        constraint fkslkdkk3ng8jds7aq9kr2pchve
            references public.work_task_series,
    constraint uc_work_task_series_unit
        unique (schedule_id, cycle_subspan_id, party_id)
);

alter table public.work_task_series_unit
    owner to postgres;

create table public.work_task_series_unit_enrollment
(
    cycle_subspan_id                  bigint not null
        constraint fkl82ixth29bbl72lbyottsnbwi
            references public.cycle_subspan,
    id                                bigint not null
        primary key,
    party_id                          bigint not null
        constraint fkn67lg827guo1617nwe5eflw72
            references public.party,
    schedule_id                       bigint not null
        constraint fk7a0mjwduh1407glgbnp87m3s0
            references public.schedule,
    user_role_id                      bigint not null
        constraint fk1xchvbews2pgirb1m9w6b1gws
            references public.user_role,
    work_project_series_enrollment_id bigint not null
        constraint fkj91dym5oskamuev6wsqhurfl7
            references public.work_project_series_enrollment,
    constraint uc_work_task_series_unit_enrollment
        unique (schedule_id, cycle_subspan_id, party_id)
);

alter table public.work_task_series_unit_enrollment
    owner to postgres;

create table public.work_task_type_closure
(
    depth     integer not null,
    weighting real    not null,
    child     bigint
        constraint fkjovvog5dslxdsa915mnyaw6vt
            references public.work_task_type,
    id        bigint  not null
        primary key,
    parent    bigint
        constraint fkq8tm3fq8hgu4wn4btar2lt8ne
            references public.work_task_type,
    unique (child, parent),
    constraint ukruayk8ag23wij47krjgqkoyp6
        unique (child, parent)
);

alter table public.work_task_type_closure
    owner to postgres;

create table public.work_task_type_cycle_layer_exclusion
(
    cycle_layer_id    bigint not null
        constraint fk4k07svi17of4cfaemlmm8k31f
            references public.cycle_layer,
    id                bigint not null
        primary key,
    work_task_type_id bigint not null
        constraint fkesrpnaubfquddkr224vy0nla7
            references public.work_task_type,
    constraint uc_work_task_type_cycle_layer_exclusion
        unique (work_task_type_id, cycle_layer_id)
);

alter table public.work_task_type_cycle_layer_exclusion
    owner to postgres;

create table public.work_task_type_resource_requirement_aud
(
    rev     integer not null
        constraint fk1wo3yyf72cdqmwkxu23ay5a75
            references public.revinfo,
    revtype smallint,
    id      bigint  not null,
    primary key (rev, id)
);

alter table public.work_task_type_resource_requirement_aud
    owner to postgres;

create table public.work_task_utilization
(
    asset_role_id bigint
        constraint fk6q3en6ql7qmil2amno1p89btp
            references public.asset_role,
    id            bigint not null
        primary key,
    work_task_id  bigint not null
        constraint fknb47sf0h6xngd481vfjcftxi4
            references public.work_task
);

alter table public.work_task_utilization
    owner to postgres;

create table public.work_task_utilization_aud
(
    rev           integer not null
        constraint fk7hp49afxkvh2lgrb2ib4ovr1i
            references public.revinfo,
    revtype       smallint,
    asset_role_id bigint,
    id            bigint  not null,
    work_task_id  bigint,
    primary key (rev, id)
);

alter table public.work_task_utilization_aud
    owner to postgres;

create view public.work_task_to_resource_view
            (work_task_type_id, provider_role_type_id, asset_role_type_id, number_required) as
SELECT wtt.id AS work_task_type_id,
       rri.provider_role_type_id,
       rri.asset_role_type_id,
       rri.number_required
FROM work_task_type wtt
         JOIN work_task_type_resource_requirement wtt_rr ON wtt.work_task_type_resource_requirement_id = wtt_rr.id
         JOIN resource_requirement_item rri ON wtt_rr.id = rri.work_task_type_resource_requirement_id;

alter table public.work_task_to_resource_view
    owner to postgres;

create view public.work_task_type_to_provider_role_type_suitability_view(work_task_type_id, party_id, rating, provider_role_type_id) as
SELECT wtt_rv.work_task_type_id,
       rt_wtt_s.party_id,
       rt_wtt_s.rating,
       rt_wtt_s.provider_role_type_id
FROM work_task_to_resource_view wtt_rv
         JOIN provider_role_type rt ON wtt_rv.provider_role_type_id = rt.id
         JOIN provider_role_type_work_task_type_suitability rt_wtt_s
              ON rt.id = rt_wtt_s.provider_role_type_id AND wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id
         JOIN party r ON r.id = rt_wtt_s.party_id
WHERE rt_wtt_s.rating > 0::double precision;

alter table public.work_task_type_to_provider_role_type_suitability_view
    owner to postgres;

create view public.work_task_type_to_party_classification(work_task_type_id, party_subset, work_task_type_to_party_class) as
SELECT work_task_type_id,
       string_agg(party_id::text, ','::text ORDER BY party_id)                                AS party_subset,
       dense_rank()
       OVER (ORDER BY (string_agg(party_id::text, ','::text ORDER BY party_id)))              AS work_task_type_to_party_class
FROM work_task_type_to_provider_role_type_suitability_view
GROUP BY work_task_type_id;

alter table public.work_task_type_to_party_classification
    owner to postgres;

create view public.party_to_work_task_type_classification(party_id, work_task_type_subset, party_to_work_task_type_class) as
SELECT party_id,
       string_agg(work_task_type_id::text, ','::text ORDER BY work_task_type_id)                                AS work_task_type_subset,
       dense_rank() OVER (ORDER BY (string_agg(work_task_type_id::text, ','::text
                                               ORDER BY work_task_type_id)))                                    AS party_to_work_task_type_class
FROM work_task_type_to_provider_role_type_suitability_view
GROUP BY party_id;

alter table public.party_to_work_task_type_classification
    owner to postgres;

create view public.work_task_type_to_asset_role_type_suitability_view(work_task_type_id, asset_id, rating, asset_role_type_id) as
SELECT wtt_rv.work_task_type_id,
       rt_wtt_s.asset_id,
       rt_wtt_s.rating,
       rt_wtt_s.asset_role_type_id
FROM work_task_to_resource_view wtt_rv
         JOIN asset_role_type rt ON wtt_rv.asset_role_type_id = rt.id
         JOIN asset_role_work_task_suitability rt_wtt_s
              ON rt.id = rt_wtt_s.asset_role_type_id AND wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id
         JOIN asset r ON r.id = rt_wtt_s.asset_id
WHERE rt_wtt_s.rating > 0::double precision;

alter table public.work_task_type_to_asset_role_type_suitability_view
    owner to postgres;

create view public.work_task_type_to_asset_classification(work_task_type_id, asset_subset, work_task_type_to_asset_class) as
SELECT work_task_type_id,
       string_agg(asset_id::text, ','::text ORDER BY asset_id)                                AS asset_subset,
       dense_rank()
       OVER (ORDER BY (string_agg(asset_id::text, ','::text ORDER BY asset_id)))              AS work_task_type_to_asset_class
FROM work_task_type_to_asset_role_type_suitability_view
GROUP BY work_task_type_id;

alter table public.work_task_type_to_asset_classification
    owner to postgres;

create view public.asset_to_work_task_type_classification(asset_id, work_task_type_subset, asset_to_work_task_type_class) as
SELECT asset_id,
       string_agg(work_task_type_id::text, ','::text ORDER BY work_task_type_id)                                AS work_task_type_subset,
       dense_rank() OVER (ORDER BY (string_agg(work_task_type_id::text, ','::text
                                               ORDER BY work_task_type_id)))                                    AS asset_to_work_task_type_class
FROM work_task_type_to_asset_role_type_suitability_view
GROUP BY asset_id;

alter table public.asset_to_work_task_type_classification
    owner to postgres;

create function public.getdayofweek(dayindex integer, startdayoffset smallint) returns character varying
    language plpgsql
as
$$
declare
    resultDay VARCHAR(10);
BEGIN
    dayIndex := (dayIndex + startDayOffset) % 7 + 1;

    CASE
        WHEN dayIndex = 1 THEN resultDay := 'Monday';
        WHEN dayIndex = 2 THEN resultDay := 'Tuesday';
        WHEN dayIndex = 3 THEN resultDay :=  'Wednesday';
        WHEN dayIndex = 4 THEN resultDay := 'Thursday';
        WHEN dayIndex = 5 THEN resultDay := 'Friday';
        WHEN dayIndex = 6 THEN resultDay := 'Saturday';
        WHEN dayIndex = 7 THEN resultDay := 'Sunday';
        ELSE resultDay := 'Invalid'; -- In case of unexpected input;
        END CASE;

    RETURN resultDay;
END;
$$;

alter function public.getdayofweek(integer, smallint) owner to postgres;

create procedure public.update_carousel_order_group(IN old_group_id uuid, IN new_group_id uuid)
    language plpgsql
as
$$
BEGIN
    WITH year_9_orders AS (
        SELECT caro.id
        FROM carousel_order_item coi
                 JOIN public.carousel_option co ON coi.assigned_carousel_option_id = co.id
                 JOIN carousel_order caro ON coi.carousel_order_id = caro.id
                 JOIN carousel car ON co.carousel_id = car.id
                 JOIN carousel_group cg ON car.carousel_group_id = cg.id
        WHERE cg.id = old_group_id
        GROUP BY caro.id
    )
    UPDATE carousel_order
    SET carousel_group_id = new_group_id
    WHERE id IN (SELECT id FROM year_9_orders);
END;
$$;

alter procedure public.update_carousel_order_group(uuid, uuid) owner to postgres;

create function public.create_classification_view(related_entity text, source_table text, classified_entity text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW %I_to_%I_classification AS
            SELECT
                %I_id,
                STRING_AGG(%I_id::text, '','' ORDER BY %I_id) AS %I_subset,
                DENSE_RANK() OVER (ORDER BY STRING_AGG(%I_id::text, '','' ORDER BY %I_id)) AS %I_to_%I_class
            FROM
                %I
            GROUP BY
                %I_id;
    ',
                   classified_entity,
                   related_entity,
                   classified_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   related_entity,
                   classified_entity,
                   related_entity,
                   source_table,
                   classified_entity
            );
END;
$$;

alter function public.create_classification_view(text, text, text) owner to postgres;

create function public.create_suitability_view(resource_entity_table text, suitability_table text, resource_entity text, role_entity_type text, role_entity_type_table text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW work_task_type_to_%I_suitability_view AS
            SELECT
                wtt_rv.work_task_type_id,
                rt_wtt_s.party_id,
                rt_wtt_s.rating,
                rt_wtt_s.provider_role_type_id
            FROM
                work_task_to_resource_view wtt_rv
            JOIN
                %I rt ON wtt_rv.%I_id = rt.id
            JOIN
                %I rt_wtt_s
                    ON rt.id = rt_wtt_s.%I_id
                    AND wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id
            JOIN
                %I r ON r.id = rt_wtt_s.%I_id
            WHERE
                rt_wtt_s.rating > 0;
    ',
                   role_entity_type,
                   role_entity_type_table,
                   role_entity_type,
                   suitability_table,
                   role_entity_type,
                   resource_entity_table,
                   resource_entity
            );
END;
$$;

alter function public.create_suitability_view(text, text, text, text, text) owner to postgres;

create function public.create_suitability_view(suitability_table text, resource_entity text, role_entity_type text) returns void
    language plpgsql
as
$$
BEGIN
    EXECUTE format('
        CREATE VIEW work_task_type_to_%I_suitability_view AS
            SELECT
                wtt_rv.work_task_type_id,
                rt_wtt_s.%I_id,
                rt_wtt_s.rating,
                rt_wtt_s.%I_id
            FROM
                work_task_to_resource_view wtt_rv
            JOIN
                %I rt ON wtt_rv.%I_id = rt.id
            JOIN
                %I rt_wtt_s
                    ON rt.id = rt_wtt_s.%I_id
                    AND wtt_rv.work_task_type_id = rt_wtt_s.work_task_type_id
            JOIN
                %I r ON r.id = rt_wtt_s.%I_id
            WHERE
                rt_wtt_s.rating > 0;
    ',
                   role_entity_type,
                   resource_entity,
                   role_entity_type,
                   role_entity_type,
                   role_entity_type,
                   suitability_table,
                   role_entity_type,
                   resource_entity,
                   resource_entity
            );
END;
$$;

alter function public.create_suitability_view(text, text, text) owner to postgres;

