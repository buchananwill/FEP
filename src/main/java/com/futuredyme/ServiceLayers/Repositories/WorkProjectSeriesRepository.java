package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface WorkProjectSeriesRepository extends JpaRepository<WorkProject, Long>, JpaSpecificationExecutor<WorkProject> {
    @Override
    @EntityGraph(WorkProject.GRAPH)
    @NotNull
    List<WorkProject> findAllById(@NotNull Iterable<Long> uuids);

    @EntityGraph(WorkProject.GRAPH)
    List<WorkProject> findBySchedule_Id(Long id);
}