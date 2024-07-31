package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface WorkProjectSeriesMetricRepository extends JpaRepository<WorkProjectSeriesMetric, Long>, JpaSpecificationExecutor<WorkProjectSeriesMetric> {
    List<WorkProjectSeriesMetric> findByWorkProjectSeries_Schedule_Id(Long id);
}