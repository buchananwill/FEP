package com.futuredyme.Entities.Metrics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface QueueTreeNodeRepository extends JpaRepository<QueueTreeNode, UUID> {
}