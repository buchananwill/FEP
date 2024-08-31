package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ResourceRequirementItemRepository extends EntityGraphJpaRepository<ResourceRequirementItem, Long>, EntityGraphJpaSpecificationExecutor<ResourceRequirementItem> {
}