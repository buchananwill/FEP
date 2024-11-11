-- VIEW FOR RETRIEVING A BUNDLE COLLECTION OF WORK SCHEMA NODE LEAFS
-- JOINING: LEAF VIEW FOR SCHEMAS, TOTAL DELIVERY ALLOCATION FOR COMPUTED ROLLUP
create view work_schema_node_leaves_and_root_roll_ups as
select wsnlv.*,
       wsn_root_rollup.delivery_allocation_sum as root_total,
       wsn_root_rollup.name                    as root_name,
       wsn_root_rollup.id                      as root_id
from work_schema_node_leaf_view wsnlv
         join work_schema_closure wsc on wsnlv.work_schema_node_id = wsc.child_id
         join work_schema_node_root_total_delivery_allocation_rollup wsn_root_rollup
              on wsn_root_rollup.id = wsc.parent_id;