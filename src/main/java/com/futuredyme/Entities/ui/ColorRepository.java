package com.futuredyme.Entities.ui;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ColorRepository extends EntityGraphJpaRepository<Color, Long>, JpaSpecificationExecutor<Color> {
}