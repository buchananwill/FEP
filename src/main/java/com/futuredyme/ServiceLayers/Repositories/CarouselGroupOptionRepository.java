package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarouselGroupOptionRepository extends JpaRepository<CarouselGroupOption, Long>, JpaSpecificationExecutor<CarouselGroupOption>{
}