package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CarouselOrderRepository extends JpaRepository<CarouselOrder, UUID> {
}