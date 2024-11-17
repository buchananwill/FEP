package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Init.InitJsonTemplateClosure;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InitJsonTemplateClosureRepository extends EntityGraphJpaRepository<InitJsonTemplateClosure, Long>, JpaSpecificationExecutor<InitJsonTemplateClosure> {
}