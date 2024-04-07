package com.futuredyme.ServiceLayers.V2.Services.CarouselGroup;

import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CarouselOrderRepository extends JpaRepository<CarouselOrder, UUID> {
}