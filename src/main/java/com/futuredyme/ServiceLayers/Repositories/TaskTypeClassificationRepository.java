package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.domain2.EntityGraph;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface TaskTypeClassificationRepository extends EntityGraphJpaRepository<TaskTypeClassification, Long>, JpaSpecificationExecutor<TaskTypeClassification> {

    List<TaskTypeClassification> findByFeasibilityReport_Id(Long id, EntityGraph entityGraph);
}