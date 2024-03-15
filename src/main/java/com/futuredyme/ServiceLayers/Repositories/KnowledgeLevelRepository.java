package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeLevelRepository extends JpaRepository<KnowledgeLevel, Long> {
    List<KnowledgeLevel> findByServiceCategory_IdOrderByLevelOrdinalAsc(Long id);

    List<KnowledgeLevel> findByServiceCategory_Name(String name);

    List<KnowledgeLevel> findByServiceCategory_NameIgnoreCase(String name);
}