package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryAllocationRepository extends JpaRepository<DeliveryAllocation, Long>  {
}