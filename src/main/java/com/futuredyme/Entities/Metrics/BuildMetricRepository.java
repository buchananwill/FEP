package com.futuredyme.Entities.Metrics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface BuildMetricRepository extends JpaRepository<BuildMetric, UUID>, JpaSpecificationExecutor<BuildMetric> {
}