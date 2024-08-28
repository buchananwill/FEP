
ALTER TABLE queue_tree_node
    DROP CONSTRAINT uc_queue_tree_node_node_number;

ALTER TABLE queue_tree_node
    ADD CONSTRAINT uc_queue_tree_node_node_number UNIQUE (node_number, build_metric_id);
