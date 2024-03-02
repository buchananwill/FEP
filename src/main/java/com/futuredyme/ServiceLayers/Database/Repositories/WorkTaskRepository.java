package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkTaskRepository extends JpaRepository<WorkTask, Long> {
}