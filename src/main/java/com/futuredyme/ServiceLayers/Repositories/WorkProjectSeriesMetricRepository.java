package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface WorkProjectSeriesMetricRepository extends JpaRepository<WorkProjectSeriesMetric, Long>, JpaSpecificationExecutor<WorkProjectSeriesMetric> {
    List<WorkProjectSeriesMetric> findByWorkProjectSeries_Schedule_Id(Long id);

    @EntityGraph(WorkProjectSeriesMetric.GRAPH)
    List<WorkProjectSeriesMetric> findByBuildMetric_Id(UUID id);
}