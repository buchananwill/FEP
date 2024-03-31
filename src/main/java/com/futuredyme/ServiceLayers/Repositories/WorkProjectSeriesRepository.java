package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkProjectSeriesRepository extends JpaRepository<WorkProjectSeries, UUID> {
    

}