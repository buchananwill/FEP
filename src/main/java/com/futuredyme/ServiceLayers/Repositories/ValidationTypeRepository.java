package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidationTypeRepository extends JpaRepository<WorkValidationType, Long> {
    WorkValidationType findByName(String name);
}