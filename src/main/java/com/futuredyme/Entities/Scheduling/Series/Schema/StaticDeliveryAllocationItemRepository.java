package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface StaticDeliveryAllocationItemRepository extends JpaRepository<StaticDeliveryAllocationItem, Long>, JpaSpecificationExecutor<StaticDeliveryAllocationItem> {

    @EntityGraph(StaticDeliveryAllocationItem.GRAPH)
    List<StaticDeliveryAllocationItem> findByStaticDeliveryAllocation_Cycle_Id(Long id);
}