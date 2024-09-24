CREATE SEQUENCE IF NOT EXISTS cycle_subspan_group_seq START WITH 1 INCREMENT BY 50;

ALTER TABLE cycle_layer_item
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE cycle_layer_item_aud
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE cycle_subspan_join
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE cycle_subspan_join_aud
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE static_delivery_allocation_item
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE static_delivery_allocation_item_aud
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE work_project_series_metric
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE work_project_series_metric_aud
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE work_task_series
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE work_task_series_aud
    DROP COLUMN cycle_subspan_group_id;
ALTER TABLE cycle_subspan_group_aud
    DROP COLUMN id;
ALTER TABLE work_project_series_node_link
    DROP COLUMN outcome_id;
ALTER TABLE work_project_series_node_link_aud
    DROP COLUMN outcome_id;
ALTER TABLE cycle_subspan_group
    DROP COLUMN id;

ALTER TABLE cycle_subspan_group
    ADD id BIGINT NOT NULL PRIMARY KEY;


ALTER TABLE cycle_subspan_group_aud
    ADD id BIGINT NOT NULL;

ALTER TABLE cycle_subspan_group_aud
    ADD CONSTRAINT pk_cycle_subspan_group_aud PRIMARY KEY (rev, id);

ALTER TABLE cycle_layer_item
    ADD cycle_subspan_group_id BIGINT NOT NULL;

ALTER TABLE cycle_layer_item
    ADD CONSTRAINT FK_CYCLE_LAYER_ITEM_ON_CYCLE_SUBSPAN_GROUP FOREIGN KEY (cycle_subspan_group_id) REFERENCES cycle_subspan_group (id);

ALTER TABLE cycle_layer_item
    ADD CONSTRAINT uc_cyclelayeritem UNIQUE (cycle_subspan_group_id, cycle_layer_id);



ALTER TABLE cycle_layer_item_aud
    ADD cycle_subspan_group_id BIGINT;


ALTER TABLE cycle_subspan_join
    ADD cycle_subspan_group_id BIGINT NOT NULL;

ALTER TABLE cycle_subspan_join
    ADD CONSTRAINT FK_CYCLE_SUBSPAN_JOIN_ON_CYCLE_SUBSPAN_GROUP FOREIGN KEY (cycle_subspan_group_id) REFERENCES cycle_subspan_group (id);

ALTER TABLE cycle_subspan_join
    ADD CONSTRAINT uc_cycle_subspan_join UNIQUE (cycle_subspan_group_id, cycle_subspan_id);



ALTER TABLE cycle_subspan_join_aud
    ADD cycle_subspan_group_id BIGINT;


ALTER TABLE static_delivery_allocation_item
    ADD cycle_subspan_group_id BIGINT NOT NULL;

ALTER TABLE static_delivery_allocation_item
    ADD CONSTRAINT FK_STATIC_DELIVERY_ALLOCATION_ITEM_ON_CYCLE_SUBSPAN_GROUP FOREIGN KEY (cycle_subspan_group_id) REFERENCES cycle_subspan_group (id);

ALTER TABLE static_delivery_allocation_item
    ADD CONSTRAINT uc_staticdeliveryallocationitem UNIQUE (cycle_subspan_group_id, static_delivery_allocation_id);



ALTER TABLE static_delivery_allocation_item_aud
    ADD cycle_subspan_group_id BIGINT;


ALTER TABLE work_project_series_metric
    ADD cycle_subspan_group_id BIGINT NOT NULL;

ALTER TABLE work_project_series_metric
    ADD CONSTRAINT FK_WORK_PROJECT_SERIES_METRIC_ON_CYCLE_SUBSPAN_GROUP FOREIGN KEY (cycle_subspan_group_id) REFERENCES cycle_subspan_group (id);

ALTER TABLE work_project_series_metric
    ADD CONSTRAINT uc_work_project_series_metric UNIQUE (cycle_subspan_group_id, work_project_series_id);



ALTER TABLE work_project_series_metric_aud
    ADD cycle_subspan_group_id BIGINT;


ALTER TABLE work_task_series
    ADD cycle_subspan_group_id BIGINT;

ALTER TABLE work_task_series
    ADD CONSTRAINT FK_WORK_TASK_SERIES_ON_CYCLE_SUBSPAN_GROUP FOREIGN KEY (cycle_subspan_group_id) REFERENCES cycle_subspan_group (id);
ALTER TABLE work_task_series
    ADD CONSTRAINT uc_8b42c2289373857dbee449ee9 UNIQUE (cycle_subspan_group_id, work_project_series_id);



ALTER TABLE work_task_series_aud
    ADD cycle_subspan_group_id BIGINT;




ALTER TABLE work_project_series_node_link
    ADD outcome_id BIGINT;

ALTER TABLE work_project_series_node_link
    ADD CONSTRAINT FK_WORK_PROJECT_SERIES_NODE_LINK_ON_OUTCOME FOREIGN KEY (outcome_id) REFERENCES cycle_subspan_group (id);
ALTER TABLE work_project_series_node_link
    ADD CONSTRAINT uc_work_project_series_node_link UNIQUE (outcome_id, queue_tree_node_id, work_project_series_id);



ALTER TABLE work_project_series_node_link_aud
    ADD outcome_id BIGINT;
