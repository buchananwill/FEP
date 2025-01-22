package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueueTreeNodeTaskRepository extends JpaRepository<QueueTreeNodeTask, Long> {
}