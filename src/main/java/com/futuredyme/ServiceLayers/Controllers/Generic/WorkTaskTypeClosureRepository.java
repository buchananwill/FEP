package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkTaskTypeClosureRepository extends JpaRepository<WorkTaskTypeClosure, Long> {
}