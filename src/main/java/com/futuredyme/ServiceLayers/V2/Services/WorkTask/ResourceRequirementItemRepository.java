package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface ResourceRequirementItemRepository extends EntityGraphJpaRepository<ResourceRequirementItem, Long>, EntityGraphJpaSpecificationExecutor<ResourceRequirementItem> {
    List<ResourceRequirementItem> findByWorkTaskType_IdIn(Collection<Long> ids);
}