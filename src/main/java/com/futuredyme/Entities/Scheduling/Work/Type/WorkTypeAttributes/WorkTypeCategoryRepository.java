package com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkTypeCategoryRepository extends EntityGraphJpaRepository<WorkTypeCategory, Long>, EntityGraphJpaSpecificationExecutor<WorkTypeCategory> {
  Optional<WorkTypeCategory> findByName(String name);

  List<WorkTypeCategory> findByNameIn(Collection<String> names);
}