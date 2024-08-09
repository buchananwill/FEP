package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface WorkProjectSeriesRepository extends JpaRepository<WorkProjectSeries, UUID>, JpaSpecificationExecutor<WorkProjectSeries> {

    @EntityGraph(WorkProjectSeries.GRAPH)
    List<WorkProjectSeries> findBySchedule_BuildMetric_Id(UUID id);

    @Override
    @EntityGraph(WorkProjectSeries.GRAPH)
    @NotNull
    List<WorkProjectSeries> findAllById(@NotNull Iterable<UUID> uuids);
}