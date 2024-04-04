package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryAllocationRepository extends JpaRepository<DeliveryAllocation, Long>  {
}