
CREATE SEQUENCE IF NOT EXISTS static_delivery_allocation_item_unit_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE static_delivery_allocation_item_unit
(
    id                                 BIGINT NOT NULL,
    work_project_series_schema_id      UUID   NOT NULL,
    cycle_subspan_id                   BIGINT NOT NULL,
    static_delivery_allocation_item_id BIGINT NOT NULL,
    CONSTRAINT pk_static_delivery_allocation_item_unit PRIMARY KEY (id)
);

CREATE TABLE static_delivery_allocation_item_unit_aud
(
    rev                                INTEGER NOT NULL,
    revtype                            SMALLINT,
    id                                 BIGINT  NOT NULL,
    work_project_series_schema_id      UUID,
    cycle_subspan_id                   BIGINT,
    static_delivery_allocation_item_id BIGINT,
    CONSTRAINT pk_static_delivery_allocation_item_unit_aud PRIMARY KEY (rev, id)
);

ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT uc_static_delivery_allocation_item_unit UNIQUE (work_project_series_schema_id, cycle_subspan_id);


ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT FK_STATICDELIVERYALLOCATIONITEMUNIT_ON_WORKPROJECTSERIESSCHEMA FOREIGN KEY (work_project_series_schema_id) REFERENCES work_project_series_schema (id);

ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT FK_STATICDELIVERYALLOCATIONITEM_ON_STATICDELIVERYALLOCATIONITEM FOREIGN KEY (static_delivery_allocation_item_id) REFERENCES static_delivery_allocation_item (id);

ALTER TABLE static_delivery_allocation_item_unit_aud
    ADD CONSTRAINT FK_STATIC_DELIVERY_ALLOCATION_ITEM_UNIT_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE static_delivery_allocation_item_unit
    ADD CONSTRAINT FK_STATIC_DELIVERY_ALLOCATION_ITEM_UNIT_ON_CYCLE_SUBSPAN FOREIGN KEY (cycle_subspan_id) REFERENCES cycle_subspan (id);

