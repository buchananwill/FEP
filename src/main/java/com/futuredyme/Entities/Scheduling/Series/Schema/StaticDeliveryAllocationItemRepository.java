package com.futuredyme.Entities.Scheduling.Series.Schema;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StaticDeliveryAllocationItemRepository extends JpaRepository<StaticDeliveryAllocationItem, Long>, JpaSpecificationExecutor<StaticDeliveryAllocationItem> {
}