ALTER TABLE carousel_group_option
    DROP CONSTRAINT fk2yfc3n3r6j6y2936bnrw4etw3;

ALTER TABLE carousel
    DROP CONSTRAINT fk32vc0nkxf2k2cnohx0e7uk23o;

ALTER TABLE work_schema_node
    DROP CONSTRAINT fk9u9aoolpd0pf41r24hruulrgw;

ALTER TABLE organization_aud
    DROP CONSTRAINT fk_organization_aud_on_idre;

ALTER TABLE carousel_order_item
    DROP CONSTRAINT fkga4n22d5wtm8kjag1ryopgthr;

ALTER TABLE carousel_option
    DROP CONSTRAINT fkq046m4c7nt8sfcmcredwvufi1;

ALTER TABLE work_schema_node
    DROP CONSTRAINT fkq6dhnri4rshsy9opnptjd4upj;

ALTER TABLE carousel_order
    DROP CONSTRAINT fks2otwpyba03l3d9848h0k0j6d;

ALTER TABLE work_schema_node
    DROP CONSTRAINT fksgc1uidn82fn34j15y07p2gmp;

ALTER TABLE carousel_order_item
    ADD CONSTRAINT FK_CAROUSEL_ORDER_ITEM_ON_ASSIGNED_CAROUSEL_OPTION FOREIGN KEY (assigned_carousel_option_id) REFERENCES carousel_option (work_schema_node_id);

ALTER TABLE work_schema_node
    ADD CONSTRAINT FK_WORK_SCHEMA_NODE_ON_CAROUSEL_OPTION FOREIGN KEY (carousel_option_id) REFERENCES carousel_option (work_schema_node_id);

ALTER TABLE carousel
    DROP COLUMN id;

ALTER TABLE carousel
    DROP COLUMN carousel_group_id;

ALTER TABLE carousel_group
    DROP COLUMN id;

ALTER TABLE carousel_option
    DROP COLUMN id;

ALTER TABLE carousel_option
    DROP COLUMN carousel_id;

ALTER TABLE carousel
    ADD carousel_group_id BIGINT NOT NULL;

ALTER TABLE carousel
    ADD CONSTRAINT FK_CAROUSEL_ON_CAROUSEL_GROUP FOREIGN KEY (carousel_group_id) REFERENCES carousel_group (work_schema_node_id);

ALTER TABLE carousel_aud
    DROP COLUMN carousel_group_id;

ALTER TABLE carousel_aud
    DROP COLUMN id;

ALTER TABLE carousel_aud
    ADD carousel_group_id BIGINT;

ALTER TABLE carousel_group_option
    DROP COLUMN carousel_group_id;

ALTER TABLE carousel_group_option
    ADD carousel_group_id BIGINT NOT NULL;

ALTER TABLE carousel_group_option
    ADD CONSTRAINT uc_carousel_group_option UNIQUE (carousel_group_id);

ALTER TABLE carousel_group_option
    ADD CONSTRAINT FK_CAROUSEL_GROUP_OPTION_ON_CAROUSEL_GROUP FOREIGN KEY (carousel_group_id) REFERENCES carousel_group (work_schema_node_id);

ALTER TABLE carousel_group_option_aud
    DROP COLUMN carousel_group_id;

ALTER TABLE carousel_group_option_aud
    ADD carousel_group_id BIGINT;

ALTER TABLE carousel_order
    DROP COLUMN carousel_group_id;

ALTER TABLE carousel_order
    ADD carousel_group_id BIGINT;

ALTER TABLE carousel_order
    ADD CONSTRAINT uc_carouselorder UNIQUE (carousel_group_id);

ALTER TABLE carousel_order
    ADD CONSTRAINT FK_CAROUSEL_ORDER_ON_CAROUSEL_GROUP FOREIGN KEY (carousel_group_id) REFERENCES carousel_group (work_schema_node_id);

ALTER TABLE carousel_order_aud
    DROP COLUMN carousel_group_id;

ALTER TABLE carousel_order_aud
    ADD carousel_group_id BIGINT;

ALTER TABLE work_schema_node
    DROP COLUMN carousel_group_id;

ALTER TABLE work_schema_node
    DROP COLUMN carousel_id;

ALTER TABLE work_schema_node
    ADD carousel_group_id BIGINT;

ALTER TABLE work_schema_node
    ADD CONSTRAINT uc_work_schema_node_carousel_group UNIQUE (carousel_group_id);

ALTER TABLE work_schema_node
    ADD CONSTRAINT FK_WORK_SCHEMA_NODE_ON_CAROUSEL_GROUP FOREIGN KEY (carousel_group_id) REFERENCES carousel_group (work_schema_node_id);

ALTER TABLE work_schema_node_aud
    DROP COLUMN carousel_group_id;

ALTER TABLE work_schema_node_aud
    DROP COLUMN carousel_id;

ALTER TABLE work_schema_node_aud
    ADD carousel_group_id BIGINT;

ALTER TABLE carousel_option
    ADD carousel_id BIGINT NOT NULL;

ALTER TABLE carousel_option
    ADD CONSTRAINT uc_1eb60f26d369ec9b69aa200bb UNIQUE (carousel_id);

ALTER TABLE carousel_option
    ADD CONSTRAINT FK_CAROUSEL_OPTION_ON_CAROUSEL FOREIGN KEY (carousel_id) REFERENCES carousel (work_schema_node_id);

ALTER TABLE carousel_option_aud
    DROP COLUMN carousel_id;

ALTER TABLE carousel_option_aud
    ADD carousel_id BIGINT;

ALTER TABLE work_schema_node
    ADD carousel_id BIGINT;

ALTER TABLE work_schema_node
    ADD CONSTRAINT uc_work_schema_node_carousel UNIQUE (carousel_id);

ALTER TABLE work_schema_node
    ADD CONSTRAINT FK_WORK_SCHEMA_NODE_ON_CAROUSEL FOREIGN KEY (carousel_id) REFERENCES carousel (work_schema_node_id);

ALTER TABLE work_schema_node_aud
    ADD carousel_id BIGINT;

ALTER TABLE carousel_aud
    ADD id BIGINT NOT NULL PRIMARY KEY;

ALTER TABLE carousel_group_aud
    DROP COLUMN id;

ALTER TABLE carousel_group_aud
    ADD id BIGINT NOT NULL PRIMARY KEY;

ALTER TABLE carousel
    ALTER COLUMN work_schema_node_id SET NOT NULL;

ALTER TABLE carousel_group
    ALTER COLUMN work_schema_node_id SET NOT NULL;

ALTER TABLE carousel_option
    ALTER COLUMN work_schema_node_id SET NOT NULL;

ALTER TABLE carousel
    ADD CONSTRAINT pk_carousel PRIMARY KEY (work_schema_node_id);

ALTER TABLE carousel_group
    ADD CONSTRAINT pk_carousel_group PRIMARY KEY (work_schema_node_id);

ALTER TABLE carousel_option
    ADD CONSTRAINT pk_carousel_option PRIMARY KEY (work_schema_node_id);
