package com.futuredyme.EntityViews.WorkSchemaNode;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository extends EntityGraphJpaRepository<WorkSchemaNodeRootTotalDeliveryAllocationRollup, Long>, JpaSpecificationExecutor<WorkSchemaNodeRootTotalDeliveryAllocationRollup> {
    @Override
    boolean existsById(Long aLong);
}