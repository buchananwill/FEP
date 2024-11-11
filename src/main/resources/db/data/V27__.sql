ALTER TABLE organization_aud
    DROP CONSTRAINT fk_organization_aud_on_idre;

ALTER TABLE person_aud
    DROP CONSTRAINT fk_person_aud_on_idre;

ALTER TABLE provider_role_aud
    DROP CONSTRAINT fk_provider_role_aud_on_idre;

ALTER TABLE user_role_aud
    DROP CONSTRAINT fk_user_role_aud_on_idre;

ALTER TABLE carousel_option
    DROP CONSTRAINT uc_1eb60f26d369ec9b69aa200bb;

ALTER TABLE carousel_group_option
    DROP CONSTRAINT uc_carousel_group_option;

alter table carousel_order_item
    drop constraint uc_carouselorderitem;

ALTER TABLE work_project_series_schema_aud
    DROP CONSTRAINT work_project_series_schema_aud_pkey;

ALTER TABLE organization_aud
    ADD CONSTRAINT FK_ORGANIZATION_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES party_aud (id, rev);

ALTER TABLE person_aud
    ADD CONSTRAINT FK_PERSON_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES party_aud (id, rev);

ALTER TABLE provider_role_aud
    ADD CONSTRAINT FK_PROVIDER_ROLE_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES role_aud (id, rev);

ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT FK_STATICDELIVERYALLOCATIONITEMUNIT_ON_WORKPROJECTSERIESSCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE user_role_aud
    ADD CONSTRAINT FK_USER_ROLE_AUD_ON_IDRE FOREIGN KEY (id, rev) REFERENCES role_aud (id, rev);

ALTER TABLE work_project_series_schema_aud
    ADD CONSTRAINT pk_work_project_series_schema_aud UNIQUE (rev, id);

ALTER TABLE carousel_option
    ADD CONSTRAINT uc_carousel_option_work_project_series_schema UNIQUE (carousel_id, work_project_series_schema_id);

ALTER TABLE carousel_group_option
    ADD CONSTRAINT uc_carousel_group_option UNIQUE (carousel_group_id, work_project_series_schema_id);

ALTER TABLE carousel_order_item
    ADD CONSTRAINT uc_carousel_order_item UNIQUE (carousel_order_id, work_project_series_schema_id);

