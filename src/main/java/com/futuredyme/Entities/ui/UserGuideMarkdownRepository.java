package com.futuredyme.Entities.ui;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserGuideMarkdownRepository extends EntityGraphJpaRepository<UserGuideMarkdown, Long>, JpaSpecificationExecutor<UserGuideMarkdown> {
}