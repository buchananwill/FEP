package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarouselOrderItemRepository extends JpaRepository<CarouselOrderItem, Long> {
    List<CarouselOrderItem> findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_LevelOrdinal(Integer levelOrdinal);
}