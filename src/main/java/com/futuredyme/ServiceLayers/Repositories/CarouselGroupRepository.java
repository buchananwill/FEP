package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CarouselGroupRepository extends JpaRepository<CarouselGroup, UUID> {
}