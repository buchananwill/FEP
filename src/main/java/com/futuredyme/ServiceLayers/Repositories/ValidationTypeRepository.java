package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidationTypeRepository extends JpaRepository<ValidationType, Long> {
}