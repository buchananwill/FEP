package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidationTypeRepository extends JpaRepository<ValidationType, Long> {
    ValidationType findByName(String name);
}