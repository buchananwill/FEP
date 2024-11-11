package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AutoCarouselGroupOptionRepository extends EntityGraphJpaRepository<AutoCarouselGroupOption, String>, JpaSpecificationExecutor<AutoCarouselGroupOption> {
}