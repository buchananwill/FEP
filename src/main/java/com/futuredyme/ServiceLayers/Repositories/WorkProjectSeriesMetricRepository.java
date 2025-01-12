package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Metrics.TaskSourceCycleSubspanGroupMetric;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface WorkProjectSeriesMetricRepository extends EntityGraphJpaRepository<TaskSourceCycleSubspanGroupMetric, Long>, EntityGraphJpaSpecificationExecutor<TaskSourceCycleSubspanGroupMetric> {
    List<TaskSourceCycleSubspanGroupMetric> findByWorkProjectSeries_Schedule_Id(Long id);

    @EntityGraph(TaskSourceCycleSubspanGroupMetric.GRAPH)
    List<TaskSourceCycleSubspanGroupMetric> findByBuildMetric_Id(Long id);

    @Override
    @NotNull
    @EntityGraph(TaskSourceCycleSubspanGroupMetric.GRAPH)
    List<TaskSourceCycleSubspanGroupMetric> findAll(@NotNull Specification<TaskSourceCycleSubspanGroupMetric> spec);

    @EntityGraph(TaskSourceCycleSubspanGroupMetric.GRAPH)
    List<TaskSourceCycleSubspanGroupMetric> findByWorkProjectSeries_IdIn(Collection<UUID> ids);
}