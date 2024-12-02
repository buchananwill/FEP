package com.futuredyme.EntityViews.time;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;

import java.util.List;

public interface CycleSubspanGroupIndexRepository extends EntityGraphJpaRepository<CycleSubspanGroupIndex, Long> {
  List<CycleSubspanGroupIndex> findByCycleId(Long cycleId);
}