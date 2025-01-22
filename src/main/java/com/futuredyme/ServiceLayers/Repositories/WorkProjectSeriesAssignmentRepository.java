package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectAssignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface WorkProjectSeriesAssignmentRepository extends JpaRepository<WorkProjectAssignment, Long>, JpaSpecificationExecutor<WorkProjectAssignment> {

    @EntityGraph(WorkProjectAssignment.GRAPH)
    List<WorkProjectAssignment> findByWorkProjectSeries_Schedule_Id(Long id);
}