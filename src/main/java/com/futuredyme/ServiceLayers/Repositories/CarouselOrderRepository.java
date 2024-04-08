package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface CarouselOrderRepository extends JpaRepository<CarouselOrder, UUID>, JpaSpecificationExecutor<CarouselOrder> {
}