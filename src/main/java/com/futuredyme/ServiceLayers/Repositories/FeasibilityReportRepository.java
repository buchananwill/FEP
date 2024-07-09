package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FeasibilityReportRepository extends JpaRepository<FeasibilityReport, Long>, JpaSpecificationExecutor<FeasibilityReport> {
}