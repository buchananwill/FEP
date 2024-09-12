package com.futuredyme.Entities.Scheduling.Series.Project;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkProjectSeriesEnrollmentRepository extends EntityGraphJpaRepository<WorkProjectSeriesEnrollment, Long>, JpaSpecificationExecutor<WorkProjectSeriesEnrollment> {
}