package com.futuredyme.EntityViews.time;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;

import java.util.List;

public interface CycleSubspanIndexRepository extends EntityGraphJpaRepository<CycleSubspanIndex, Long> {
  List<CycleSubspanIndex> findByCycleId(Long cycleId);
}