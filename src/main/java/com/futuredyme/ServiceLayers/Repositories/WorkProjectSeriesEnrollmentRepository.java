package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkProjectSeriesEnrollmentRepository extends EntityGraphJpaRepository<WorkProjectSeriesEnrollment, Long>, JpaSpecificationExecutor<WorkProjectSeriesEnrollment> {
}