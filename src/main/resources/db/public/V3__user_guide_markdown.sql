CREATE TABLE user_guide_markdown (
                                     id BIGSERIAL PRIMARY KEY,
                                     html_id VARCHAR UNIQUE NOT NULL,
                                     content VARCHAR,
                                     block_position INT UNIQUE NOT NULL,
                                     level INT
);

CREATE TABLE user_guide_markdown_closure (
                                             id BIGSERIAL PRIMARY KEY,
                                             parent_id BIGINT REFERENCES user_guide_markdown(id) NOT NULL,
                                             child_id BIGINT REFERENCES user_guide_markdown(id) NOT NULL,
                                             depth INT NOT NULL,
                                             CONSTRAINT unique_relation_parent_child UNIQUE (parent_id, child_id),
                                             CONSTRAINT unique_parent_each_depth UNIQUE (child_id, depth)
)