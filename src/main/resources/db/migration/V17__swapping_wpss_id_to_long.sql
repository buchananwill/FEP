CREATE SEQUENCE IF NOT EXISTS work_project_series_schema_seq START WITH 1 INCREMENT BY 50;




-- Drop all the FK relations first
ALTER TABLE carousel_group_option
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE work_project_series_aud
    DROP COLUMN work_project_series_schema;

ALTER TABLE work_project_series
    DROP COLUMN work_project_series_schema;

ALTER TABLE carousel_group_option_aud
    DROP COLUMN work_project_series_schema_id;
ALTER TABLE carousel_option
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE carousel_option_aud
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE static_delivery_allocation_item_unit
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE static_delivery_allocation_item_unit_aud
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE carousel_order_item
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE delivery_allocation
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE delivery_allocation_aud
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE work_schema_node
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE work_schema_node_aud
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE carousel_order_item_aud
    DROP COLUMN work_project_series_schema_id;

ALTER TABLE work_project_series_schema_aud
    DROP COLUMN id;


-- Then drop the original PK
ALTER TABLE work_project_series_schema
    DROP COLUMN id;


-- Add the new PK
ALTER TABLE work_project_series_schema
    ADD id BIGINT NOT NULL PRIMARY KEY;

ALTER TABLE work_project_series_schema_aud
    ADD id BIGINT NOT NULL PRIMARY KEY;



-- Then add the relations back
ALTER TABLE work_project_series
    ADD work_project_series_schema BIGINT NOT NULL;
ALTER TABLE work_project_series
    ADD CONSTRAINT FK_WORK_PROJECT_SERIES_ON_WORK_PROJECT_SERIES_SCHEMA FOREIGN KEY (work_project_series_schema) REFERENCES work_project_series_schema (id);

ALTER TABLE work_project_series_aud
    ADD work_project_series_schema BIGINT;

ALTER TABLE carousel_group_option
    ADD work_project_series_schema_id BIGINT NOT NULL;

ALTER TABLE carousel_group_option
    ADD CONSTRAINT uc_carousel_group_option UNIQUE (work_project_series_schema_id);

ALTER TABLE carousel_group_option
    ADD CONSTRAINT FK_CAROUSEL_GROUP_OPTION_ON_WORK_PROJECT_SERIES_SCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE carousel_group_option_aud
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE carousel_option
    ADD work_project_series_schema_id BIGINT NOT NULL;

ALTER TABLE carousel_option
    ADD CONSTRAINT uc_1eb60f26d369ec9b69aa200bb UNIQUE (work_project_series_schema_id);

ALTER TABLE carousel_option
    ADD CONSTRAINT FK_CAROUSEL_OPTION_ON_WORK_PROJECT_SERIES_SCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE carousel_option_aud
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE carousel_order_item
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE carousel_order_item
    ADD CONSTRAINT uc_carouselorderitem UNIQUE (work_project_series_schema_id);

ALTER TABLE carousel_order_item
    ADD CONSTRAINT FK_CAROUSEL_ORDER_ITEM_ON_WORK_PROJECT_SERIES_SCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE carousel_order_item_aud
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE delivery_allocation
    ADD work_project_series_schema_id BIGINT NOT NULL;

ALTER TABLE delivery_allocation
    ADD CONSTRAINT FK_DELIVERY_ALLOCATION_ON_WORK_PROJECT_SERIES_SCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE delivery_allocation_aud
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE static_delivery_allocation_item_unit
    ADD work_project_series_schema_id BIGINT NOT NULL;

ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT uc_static_delivery_allocation_item_unit UNIQUE (work_project_series_schema_id);

ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT FK_STATICDELIVERYALLOCATIONITEMUNIT_ON_WORKPROJECTSERIESSCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE static_delivery_allocation_item_unit_aud
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE work_schema_node
    ADD work_project_series_schema_id BIGINT;

ALTER TABLE work_schema_node
    ADD CONSTRAINT FK_WORK_SCHEMA_NODE_ON_WORK_PROJECT_SERIES_SCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE work_schema_node_aud
    ADD work_project_series_schema_id BIGINT;
