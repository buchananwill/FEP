package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.CarouselScheduling.Carousel;

import java.util.UUID;

public interface CarouselRepository extends EntityGraphJpaRepository<Carousel, UUID>, EntityGraphJpaSpecificationExecutor<Carousel> {


}