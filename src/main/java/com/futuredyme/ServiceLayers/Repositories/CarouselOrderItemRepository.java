package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarouselOrderItemRepository extends JpaRepository<CarouselOrderItem, Long>, JpaSpecificationExecutor<CarouselOrderItem> {

}