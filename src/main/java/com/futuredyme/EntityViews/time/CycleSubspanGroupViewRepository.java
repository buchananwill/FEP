package com.futuredyme.EntityViews.time;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface CycleSubspanGroupViewRepository extends EntityGraphJpaRepository<CycleSubspanGroupView, Long>, JpaSpecificationExecutor<CycleSubspanGroupView> {
    List<CycleSubspanGroupView> findById_IdInAndId_JoinOrdinal(Collection<Long> ids, Integer joinOrdinal);

    List<CycleSubspanGroupView> findByCycleId(Long cycleId);
}