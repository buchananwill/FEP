package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface CarouselOrderItemRepository extends JpaRepository<CarouselOrderItem, Long>, JpaSpecificationExecutor<CarouselOrderItem> {
    List<CarouselOrderItem> findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_LevelOrdinal(Integer levelOrdinal);

    @EntityGraph(value = CarouselOrderItem.CAROUSEL_ORDER_ITEM_GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    List<CarouselOrderItem> findByCarouselOrder_UserRole_IdIn(Collection<Long> ids);
}