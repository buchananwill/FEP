
CREATE SEQUENCE IF NOT EXISTS work_task_series_resource_requirement_item_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE work_task_series_resource_requirement_item
(
    id                           BIGINT NOT NULL,
    work_task_series_id          BIGINT NOT NULL,
    asset_role_type_id           BIGINT,
    provider_role_type_id        BIGINT,
    asset_role_fulfillment_id    BIGINT,
    provider_role_fulfillment_id BIGINT,
    CONSTRAINT pk_work_task_series_resource_requirement_item PRIMARY KEY (id)
);

ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT uc_work_task_series_resource_requirement_item_asset UNIQUE (work_task_series_id, asset_role_fulfillment_id);

ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT uc_work_task_series_resource_requirement_item_provider UNIQUE (work_task_series_id, provider_role_fulfillment_id);


ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT FK_WORKTASKSERIESRESOURCEREQUIREMENTITEM_ON_ASSETROLETYPE FOREIGN KEY (asset_role_type_id) REFERENCES asset_role_type (id);

ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT FK_WORKTASKSERIESRESOURCEREQUIREMENTITEM_ON_PROVIDERROLETYPE FOREIGN KEY (provider_role_type_id) REFERENCES provider_role_type (id);

ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT FK_WORKTASKSERIESRESOURCEREQUIREMENTITEM_ON_WORKTASKSERIES FOREIGN KEY (work_task_series_id) REFERENCES work_task_series (id);

ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT FK_WORKTASKSERIESRESOURCEREQUIREMENT_ON_PROVIDERROLEFULFILLMENT FOREIGN KEY (provider_role_fulfillment_id) REFERENCES provider_role (id);

ALTER TABLE work_task_series_resource_requirement_item
    ADD CONSTRAINT FK_WORK_TASK_SERIES_RESOURCE_REQUIREMENT_ITEM_ON_ASSET_ROLE FOREIGN KEY (asset_role_fulfillment_id) REFERENCES asset_role (id);


CREATE TABLE work_task_series_resource_requirement_item_aud
(
    rev                          INTEGER NOT NULL,
    revtype                      SMALLINT,
    id                           BIGINT  NOT NULL,
    work_task_series_id          BIGINT,
    asset_role_type_id           BIGINT,
    provider_role_type_id        BIGINT,
    asset_role_fulfillment_id    BIGINT,
    provider_role_fulfillment_id BIGINT,
    CONSTRAINT pk_work_task_series_resource_requirement_item_aud PRIMARY KEY (rev, id)
);


ALTER TABLE work_task_series_resource_requirement_item_aud
    ADD CONSTRAINT FK_WORK_TASK_SERIES_RESOURCE_REQUIREMENT_ITEM_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);



CREATE OR REPLACE FUNCTION check_fulfillment_type() RETURNS TRIGGER AS $$
BEGIN
    -- Check if provider role type matches
    IF NEW.provider_role_fulfillment_id IS NOT NULL THEN
        PERFORM 1 FROM provider_role
        WHERE id = NEW.provider_role_fulfillment_id
          AND type_id = NEW.provider_role_type_id;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'Provider role type does not match the requirement';
        END IF;
    END IF;

    -- Check if asset role type matches
    IF NEW.asset_role_fulfillment_id IS NOT NULL THEN
        PERFORM 1 FROM asset_role
        WHERE id = NEW.asset_role_fulfillment_id
          AND type_id = NEW.asset_role_type_id;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'Asset role type does not match the requirement';
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply trigger before inserting or updating records in work_task_series_resource_requirement_item
CREATE TRIGGER trigger_check_fulfillment_type
    BEFORE INSERT OR UPDATE ON work_task_series_resource_requirement_item
    FOR EACH ROW
EXECUTE FUNCTION check_fulfillment_type();
