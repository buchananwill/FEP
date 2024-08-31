package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InteractionBasedValidationRepository extends JpaRepository<InteractionBasedValidation, Long>, JpaSpecificationExecutor<InteractionBasedValidation> {
}