package com.futuredyme.EntityViews;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;

import java.util.List;

public interface WorkTaskCycleSubspanAssignmentRepository extends EntityGraphJpaRepository<WorkTaskCycleSubspanAssignment, WorkTaskCycleSubspanAssignmentId> {
  List<WorkTaskCycleSubspanAssignment> findByScheduleId(Long scheduleId);
}