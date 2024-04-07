package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarouselOptionRepository extends JpaRepository<CarouselOption, Long> {
}