package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkValidationTypeRepository extends EntityGraphJpaRepository<WorkValidationType, Long>, JpaSpecificationExecutor<WorkValidationType> {
}