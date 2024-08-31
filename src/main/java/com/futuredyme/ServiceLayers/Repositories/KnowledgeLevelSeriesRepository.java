package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KnowledgeLevelSeriesRepository extends JpaRepository<KnowledgeLevelSeries, Long>, JpaSpecificationExecutor<KnowledgeLevelSeries> {
    KnowledgeLevelSeries findByName(String name);

    KnowledgeLevelSeries findByNameIgnoreCase(String name);
}