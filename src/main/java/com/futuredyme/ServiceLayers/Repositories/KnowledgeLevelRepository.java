package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface KnowledgeLevelRepository extends JpaRepository<KnowledgeLevel, Long>, JpaSpecificationExecutor<KnowledgeLevel> {
    List<KnowledgeLevel> findByServiceCategory_IdOrderByLevelOrdinalAsc(Long id);

    List<KnowledgeLevel> findByServiceCategory_Name(String name);

    List<KnowledgeLevel> findByServiceCategory_NameIgnoreCase(String name);

    Optional<KnowledgeLevel> findByServiceCategory_IdAndName(Long id, String name);
}