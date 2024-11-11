package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface KnowledgeLevelRepository extends JpaRepository<KnowledgeLevel, Long>, JpaSpecificationExecutor<KnowledgeLevel> {

    List<KnowledgeLevel> findByNameIn(Collection<String> names);
}