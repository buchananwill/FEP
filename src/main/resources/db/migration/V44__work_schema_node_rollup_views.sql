create view carousel_aggregated_allocations_managed as
select car.*, rank as delivery_allocation_rank, MAX(rea.size) as rank_size
from carousel car
         join work_schema_closure wsc on wsc.child_id = car.work_schema_node_id
         join work_schema_closure wsc_car_par on wsc_car_par.parent_id = car.work_schema_node_id
         join work_schema_node_leaf_view wsnlv on wsnlv.work_schema_node_id = wsc_car_par.child_id
         join ranked_expanded_allocations rea on wsnlv.work_project_series_schema_id = rea.work_project_series_schema_id
group by rea.rank, car.work_schema_node_id
order by car.work_schema_node_id, delivery_allocation_rank;

create view custom_carousels as
select wsn.id, wsn.priority, wsn.allow_bundle, wsn.name, wsn.prefer_carousel, wsn.dominance_factor, wsn.work_project_series_schema_id
from work_schema_node wsn
where wsn.id not in (select carousel.work_schema_node_id from carousel)
  and wsn.allow_bundle = false
  and wsn.prefer_carousel = true;

create view carousel_aggregated_allocations_custom as
with aggregated_carousel_delivery_allocations as (select cc.id,
                                                         rank          as delivery_allocation_rank,
                                                         MAX(rea.size) as rank_size
                                                  from custom_carousels cc
                                                           join work_schema_closure wsc on wsc.parent_id = cc.id
                                                           join work_schema_node_leaf_view wsnlv
                                                                on wsnlv.work_schema_node_id = wsc.child_id
                                                           join ranked_expanded_allocations rea
                                                                on wsnlv.work_project_series_schema_id = rea.work_project_series_schema_id
                                                  group by rea.rank, cc.id)
select cc2.*, acda.delivery_allocation_rank, acda.rank_size
from custom_carousels cc2
         join aggregated_carousel_delivery_allocations acda on acda.id = cc2.id;

create view leaf_node_ids_on_a_carousel as
select distinct wsc.child_id
from work_schema_closure wsc
where wsc.parent_id in (select distinct caac.id from carousel_aggregated_allocations_custom caac)
   or wsc.parent_id in (select distinct caam.work_schema_node_id from carousel_aggregated_allocations_managed caam);

create view leaf_nodes_open_bundled as
select wsnlv.*
from work_schema_node_leaf_view wsnlv
where wsnlv.work_schema_node_id not in (select lnioac.child_id from leaf_node_ids_on_a_carousel lnioac);

create view leaf_nodes_with_ranked_expanded_allocations as
select lnob.*, rea.size as rank_size, rea.rank as delivery_allocation_rank
from leaf_nodes_open_bundled lnob
         join ranked_expanded_allocations rea on rea.work_project_series_schema_id = lnob.work_project_series_schema_id;

create view work_schema_node_rollup_aggregated_allocations as
WITH combined_rank_sizes AS (SELECT wsc.parent_id AS root_node_id, caam.rank_size, caam.delivery_allocation_rank
                             FROM carousel_aggregated_allocations_managed caam
                                      JOIN work_schema_closure wsc ON wsc.child_id = caam.work_schema_node_id

                             UNION ALL

                             SELECT wsc.parent_id AS root_node_id, caac.rank_size, caac.delivery_allocation_rank
                             FROM carousel_aggregated_allocations_custom caac
                                      JOIN work_schema_closure wsc ON wsc.child_id = caac.id

                             UNION ALL

                             SELECT wsc.parent_id AS root_node_id, lnwrea.rank_size, lnwrea.delivery_allocation_rank
                             FROM leaf_nodes_with_ranked_expanded_allocations lnwrea
                                      JOIN work_schema_closure wsc ON wsc.child_id = lnwrea.work_schema_node_id)
SELECT root_node_id, rank_size, COUNT(*) AS rank_size_count
FROM combined_rank_sizes
GROUP BY root_node_id, rank_size
ORDER BY root_node_id, rank_size;


create view work_schema_node_root_total_delivery_allocation_rollup as
with wsnr_allocation_areas as (select wsnr.id,
                                      (wsnraa.rank_size_count * wsnraa.rank_size) as allocation_area_per_size,
                                      wsnraa.rank_size
                               from work_schema_node_rollup_aggregated_allocations wsnraa
                                        join work_schema_node_roots wsnr on wsnr.id = wsnraa.root_node_id
                               group by wsnr.id, wsnraa.rank_size, wsnraa.rank_size_count)
select wsnr2.id, wsnr2.name, sum(wsnr_allocation_areas.allocation_area_per_size) as delivery_allocation_sum
from work_schema_node_roots wsnr2
         join wsnr_allocation_areas on wsnr_allocation_areas.id = wsnr2.id
group by wsnr2.id, wsnr2.name;

