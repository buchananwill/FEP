package com.futuredyme.Entities.Scheduling.Work.Type;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkTaskTypeResourceRequirementRepository extends JpaRepository<WorkTaskTypeResourceRequirement, Long>, JpaSpecificationExecutor<WorkTaskTypeResourceRequirement> {
}