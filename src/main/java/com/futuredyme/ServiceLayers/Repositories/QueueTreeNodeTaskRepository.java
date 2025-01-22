package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QueueTreeNodeTaskRepository extends JpaRepository<QueueTreeNodeTask, Long> {
    List<QueueTreeNodeTask> findByQueueTreeNode_Id(Long id);
}