create table
    refresh_tokens (
                       id bigserial not null,
                       token character varying(255) not null,
                       user_id character varying(255) not null,
                       revoked boolean default false not null,
                       created_at timestamp with time zone default now() not null,
                       updated_at timestamp with time zone default now() not null,
                       parent character varying(255) null,
                       session_id uuid null,
                       constraint refresh_tokens_pkey primary key (id),
                       constraint refresh_tokens_token_unique unique (token)
) ;

create index if not exists refresh_tokens_parent_idx on refresh_tokens using btree (parent);

create index if not exists refresh_tokens_session_id_revoked_idx on refresh_tokens using btree (session_id, revoked);

create index if not exists refresh_tokens_updated_at_idx on refresh_tokens using btree (updated_at desc);