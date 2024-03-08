package com.futuredyme.Data.Generic.Scheduling.Series.Project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkProjectSeriesRepository extends JpaRepository<WorkProjectSeries, UUID> {
    

}