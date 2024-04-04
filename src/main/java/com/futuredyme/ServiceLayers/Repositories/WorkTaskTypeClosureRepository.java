package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeClosure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkTaskTypeClosureRepository extends JpaRepository<WorkTaskTypeClosure, Long> {
}