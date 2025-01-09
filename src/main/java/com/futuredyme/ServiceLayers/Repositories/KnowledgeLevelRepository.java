package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface KnowledgeLevelRepository extends JpaRepository<KnowledgeLevel, Long>, JpaSpecificationExecutor<KnowledgeLevel> {

    List<KnowledgeLevel> findByNameIn(Collection<String> names);
}