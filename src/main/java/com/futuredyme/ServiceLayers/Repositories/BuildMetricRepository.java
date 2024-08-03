package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.BuildMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface BuildMetricRepository extends JpaRepository<BuildMetric, UUID>, JpaSpecificationExecutor<BuildMetric> {
}