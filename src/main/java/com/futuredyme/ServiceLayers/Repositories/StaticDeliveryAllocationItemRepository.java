package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.Entities.Time.Cycle;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface StaticDeliveryAllocationItemRepository extends JpaRepository<StaticDeliveryAllocationItem, Long>, JpaSpecificationExecutor<StaticDeliveryAllocationItem> {

    @EntityGraph(StaticDeliveryAllocationItem.GRAPH)
    List<StaticDeliveryAllocationItem> findByStaticDeliveryAllocation_Cycle_Id(Long id);

    List<StaticDeliveryAllocationItem> findByStaticDeliveryAllocation_CycleAndStaticDeliveryAllocation_DeliveryAllocation_WorkProjectSeriesSchema_IdIn(Cycle cycle, Collection<Long> ids);

    List<StaticDeliveryAllocationItem> findByStaticDeliveryAllocation_Cycle_IdAndStaticDeliveryAllocation_DeliveryAllocation_WorkProjectSeriesSchema_IdIn(Long id, Collection<Long> ids);
}