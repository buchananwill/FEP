drop table work_project_aud;

create table work_project_aud
(
    id                                bigint    not null,
    rev                               integer not null
        constraint fkqihq0b3ejihewvyh4xvmhgc1l
            references revinfo,
    revtype                           smallint,
    schedule_id                       bigint,
    organization_id        bigint,
    source_node_id         bigint,
    completed_status                  boolean,
    work_schema        bigint,
    work_type_id                 bigint,
    primary key (rev, id)
);