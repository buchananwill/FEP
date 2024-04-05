package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarouselGroupOptionRepository extends JpaRepository<CarouselGroupOption, Long> {
}