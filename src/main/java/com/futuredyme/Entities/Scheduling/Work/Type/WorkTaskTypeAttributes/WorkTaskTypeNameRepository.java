package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkTaskTypeNameRepository extends EntityGraphJpaRepository<WorkTaskTypeName, Long>, EntityGraphJpaSpecificationExecutor<WorkTaskTypeName> {
  Optional<WorkTaskTypeName> findByName(String name);

  List<WorkTaskTypeName> findByNameIn(Collection<String> names);
}