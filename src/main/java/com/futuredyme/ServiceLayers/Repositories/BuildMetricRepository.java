package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.BuildMetric;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface BuildMetricRepository extends JpaRepository<BuildMetric, UUID>, JpaSpecificationExecutor<BuildMetric> {

    @Override
    @NotNull
    @EntityGraph(BuildMetric.GRAPH)
    Optional<BuildMetric> findById(@NotNull UUID uuid);
}