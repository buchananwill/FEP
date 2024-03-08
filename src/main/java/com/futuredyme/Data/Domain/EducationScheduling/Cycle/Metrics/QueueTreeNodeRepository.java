package com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface QueueTreeNodeRepository extends JpaRepository<QueueTreeNode, UUID> {
}