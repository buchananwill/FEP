package com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KnowledgeDomainClosureRepository extends EntityGraphJpaRepository<KnowledgeDomainClosure, Long>, JpaSpecificationExecutor<KnowledgeDomainClosure> {
}