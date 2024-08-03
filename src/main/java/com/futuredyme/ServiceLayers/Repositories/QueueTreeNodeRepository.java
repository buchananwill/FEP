package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.QueueTreeNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface QueueTreeNodeRepository extends JpaRepository<QueueTreeNode, UUID> {
}