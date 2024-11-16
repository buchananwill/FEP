package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CarouselOrderRepository extends EntityGraphJpaRepository<CarouselOrder, UUID>, EntityGraphJpaSpecificationExecutor<CarouselOrder> {

    @Override
    @NotNull
    @EntityGraph(CarouselOrder.GRAPH)
    List<CarouselOrder> findAll(@NotNull Specification<CarouselOrder> spec);

    List<CarouselOrder> findByUserRole_IdIn(Collection<Long> ids);

    List<CarouselOrder> findByCarouselGroup_Name(String name);
}