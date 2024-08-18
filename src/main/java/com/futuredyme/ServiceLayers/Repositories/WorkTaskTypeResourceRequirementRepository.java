package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkTaskTypeResourceRequirementRepository extends JpaRepository<WorkTaskTypeResourceRequirement, Long>, JpaSpecificationExecutor<WorkTaskTypeResourceRequirement> {
}