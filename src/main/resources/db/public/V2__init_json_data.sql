CREATE TABLE IF NOT EXISTS init_data_type (
                                id BIGSERIAL PRIMARY KEY,
                                name VARCHAR UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS init_json_template (
                                    id BIGSERIAL PRIMARY KEY,
                                    name VARCHAR NOT NULL,
                                    content jsonb NOT NULL,
                                    data_type BIGINT REFERENCES init_data_type(id) NOT NULL,
                                    UNIQUE (name, data_type)
);

CREATE TABLE IF NOT EXISTS init_json_template_closure (
                                            id BIGSERIAL PRIMARY KEY,
                                            parent_id BIGINT REFERENCES init_json_template(id) NOT NULL,
                                            child_id BIGINT REFERENCES init_json_template(id) NOT NULL,
                                            depth INT,
                                            UNIQUE (parent_id, child_id),
                                            CHECK (
                                                (parent_id = child_id AND depth = 0) OR
                                                (parent_id <> child_id AND depth > 0)
                                                )
);

ALTER TABLE tenancy ADD COLUMN init_json_template_baseline BIGINT REFERENCES init_json_template(id)