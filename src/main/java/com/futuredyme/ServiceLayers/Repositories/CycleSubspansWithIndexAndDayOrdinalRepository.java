package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.time.CycleSubspansWithIndexAndDayOrdinal;

import java.util.List;

public interface CycleSubspansWithIndexAndDayOrdinalRepository extends EntityGraphJpaRepository<CycleSubspansWithIndexAndDayOrdinal, Long> {
  List<CycleSubspansWithIndexAndDayOrdinal> findByCycleId(Long cycleId);
}