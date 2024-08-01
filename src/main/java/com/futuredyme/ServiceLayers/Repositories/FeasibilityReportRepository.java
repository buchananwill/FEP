package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface FeasibilityReportRepository extends JpaRepository<FeasibilityReport, Long>, JpaSpecificationExecutor<FeasibilityReport> {

    @Override
    @NotNull
    @EntityGraph(FeasibilityReport.GRAPH)
    Optional<FeasibilityReport> findById(@NotNull Long aLong);
}