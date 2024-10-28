ALTER TABLE asset_role
    ADD color_id BIGINT;

ALTER TABLE asset_role_aud
    ADD color_id BIGINT;

ALTER TABLE knowledge_domain
    ADD color_id BIGINT;

ALTER TABLE knowledge_domain_aud
    ADD color_id BIGINT;

ALTER TABLE knowledge_level
    ADD color_id BIGINT;

ALTER TABLE knowledge_level_aud
    ADD color_id BIGINT;

ALTER TABLE knowledge_level_series
    ADD color_id BIGINT;

ALTER TABLE knowledge_level_series_aud
    ADD color_id BIGINT;

ALTER TABLE organization_type
    ADD color_id BIGINT;

ALTER TABLE party
    ADD color_id BIGINT;

ALTER TABLE party_aud
    ADD color_id BIGINT;

ALTER TABLE provider_role
    ADD color_id BIGINT;

ALTER TABLE provider_role_aud
    ADD color_id BIGINT;

ALTER TABLE provider_role_type
    ADD color_id BIGINT;

ALTER TABLE provider_role_type_aud
    ADD color_id BIGINT;

ALTER TABLE user_role
    ADD color_id BIGINT;

ALTER TABLE user_role_aud
    ADD color_id BIGINT;

ALTER TABLE user_role_type
    ADD color_id BIGINT;

ALTER TABLE user_role_type_aud
    ADD color_id BIGINT;

ALTER TABLE work_task_type_name
    ADD color_id BIGINT;

ALTER TABLE work_task_type_name_aud
    ADD color_id BIGINT;

ALTER TABLE asset_role
    ADD CONSTRAINT FK_ASSET_ROLE_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE knowledge_domain
    ADD CONSTRAINT FK_KNOWLEDGE_DOMAIN_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE knowledge_level
    ADD CONSTRAINT FK_KNOWLEDGE_LEVEL_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE knowledge_level_series
    ADD CONSTRAINT FK_KNOWLEDGE_LEVEL_SERIES_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE organization_type
    ADD CONSTRAINT FK_ORGANIZATION_TYPE_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE party
    ADD CONSTRAINT FK_PARTY_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE provider_role
    ADD CONSTRAINT FK_PROVIDER_ROLE_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE provider_role_type
    ADD CONSTRAINT FK_PROVIDER_ROLE_TYPE_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE user_role
    ADD CONSTRAINT FK_USER_ROLE_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE user_role_type
    ADD CONSTRAINT FK_USER_ROLE_TYPE_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);

ALTER TABLE work_task_type_name
    ADD CONSTRAINT FK_WORK_TASK_TYPE_NAME_ON_COLOR FOREIGN KEY (color_id) REFERENCES color (id);
