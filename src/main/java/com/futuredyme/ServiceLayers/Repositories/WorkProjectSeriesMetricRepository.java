package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface WorkProjectSeriesMetricRepository extends EntityGraphJpaRepository<WorkProjectSeriesMetric, Long>, EntityGraphJpaSpecificationExecutor<WorkProjectSeriesMetric> {
    List<WorkProjectSeriesMetric> findByWorkProjectSeries_Schedule_Id(Long id);

    @EntityGraph(WorkProjectSeriesMetric.GRAPH)
    List<WorkProjectSeriesMetric> findByBuildMetric_Id(Long id);

    @Override
    @NotNull
    @EntityGraph(WorkProjectSeriesMetric.GRAPH)
    List<WorkProjectSeriesMetric> findAll(@NotNull Specification<WorkProjectSeriesMetric> spec);

    @EntityGraph(WorkProjectSeriesMetric.GRAPH)
    List<WorkProjectSeriesMetric> findByWorkProjectSeries_IdIn(Collection<UUID> ids);
}