package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.ValidationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidationTypeRepository extends JpaRepository<ValidationType, Long> {
}