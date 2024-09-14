package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;

import java.util.UUID;

public interface CarouselRepository extends EntityGraphJpaRepository<Carousel, Long>, EntityGraphJpaSpecificationExecutor<Carousel> {


}