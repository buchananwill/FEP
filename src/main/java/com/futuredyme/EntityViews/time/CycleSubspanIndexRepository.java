package com.futuredyme.EntityViews.time;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CycleSubspanIndexRepository extends EntityGraphJpaRepository<CycleSubspanIndex, Long> {
  List<CycleSubspanIndex> findByCycleId(Long cycleId);

  @Query("select max(c.cycleSubspanIndex) from CycleSubspanIndex c where c.cycleId = :cycleId")
  Integer findMaxIndexForCycleId(Long cycleId);
}