package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface WorkTaskSeriesRepository extends EntityGraphJpaRepository<WorkTask, Long>, JpaSpecificationExecutor<WorkTask> {
  List<WorkTask> findByWorkProjectSeries_Schedule(Schedule schedule);

  List<WorkTask> findByWorkProjectSeries_Schedule_Id(Long id);
}