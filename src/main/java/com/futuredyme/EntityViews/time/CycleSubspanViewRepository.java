package com.futuredyme.EntityViews.time;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CycleSubspanViewRepository extends EntityGraphJpaRepository<CycleSubspanView, Long>, JpaSpecificationExecutor<CycleSubspanView> {

  List<CycleSubspanView> findByCycleId(Long cycleId);
}