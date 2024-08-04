package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface WorkProjectSeriesAssignmentRepository extends JpaRepository<WorkProjectSeriesAssignment, Long>, JpaSpecificationExecutor<WorkProjectSeriesAssignment> {

    @EntityGraph(WorkProjectSeriesAssignment.GRAPH)
    List<WorkProjectSeriesAssignment> findByWorkProjectSeries_Schedule_Id(Long id);
}