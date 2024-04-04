package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarouselGroupOptionRepository extends JpaRepository<CarouselGroupOption, Long> {
}