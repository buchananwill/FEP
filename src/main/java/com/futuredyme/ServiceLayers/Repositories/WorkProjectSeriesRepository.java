package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface WorkProjectSeriesRepository extends JpaRepository<WorkProjectSeries, UUID>, JpaSpecificationExecutor<WorkProjectSeries> {
    

}