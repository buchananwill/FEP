package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface CarouselOrderRepository extends EntityGraphJpaRepository<CarouselOrder, UUID>, EntityGraphJpaSpecificationExecutor<CarouselOrder> {

    @Override
    @NotNull
    @EntityGraph(CarouselOrder.GRAPH)
    List<CarouselOrder> findAll(@NotNull Specification<CarouselOrder> spec);
}