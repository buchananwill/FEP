package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface WorkTaskSeriesRepository extends EntityGraphJpaRepository<WorkTaskSeries, Long>, JpaSpecificationExecutor<WorkTaskSeries> {
  List<WorkTaskSeries> findByWorkProjectSeries_Schedule(Schedule schedule);

  List<WorkTaskSeries> findByWorkProjectSeries_Schedule_Id(Long id);
}