package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarouselOptionRepository extends JpaRepository<CarouselOption, Long>, JpaSpecificationExecutor<CarouselOption> {
}