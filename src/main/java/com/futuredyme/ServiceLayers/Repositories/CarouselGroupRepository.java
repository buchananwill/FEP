package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface CarouselGroupRepository extends JpaRepository<CarouselGroup, Long>, JpaSpecificationExecutor<CarouselGroup> {

    Optional<CarouselGroup> findByKnowledgeLevel_LevelOrdinalAndKnowledgeLevel_KnowledgeLevelSeries_Id(Integer levelOrdinal, Long knowledgeLevelSeriesId);
}