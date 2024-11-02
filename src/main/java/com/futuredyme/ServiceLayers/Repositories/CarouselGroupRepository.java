package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public interface CarouselGroupRepository extends JpaRepository<CarouselGroup, Long>, JpaSpecificationExecutor<CarouselGroup> {

    Optional<CarouselGroup> findByKnowledgeLevel_LevelOrdinalAndKnowledgeLevel_KnowledgeLevelSeries_Id(Integer levelOrdinal, Long knowledgeLevelSeriesId);

    @EntityGraph(CarouselGroup.GRAPH)
    @NotNull
    Optional<CarouselGroup> findById(@NotNull Long id);

    List<CarouselGroup> findByNameIn(Collection<String> names);

    CarouselGroup findByName(String name);
}
