package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectEnrollment;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkProjectEnrollmentRepository extends EntityGraphJpaRepository<WorkProjectEnrollment, Long>, JpaSpecificationExecutor<WorkProjectEnrollment> {
}