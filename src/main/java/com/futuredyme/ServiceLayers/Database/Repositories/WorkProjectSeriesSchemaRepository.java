package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;


public interface WorkProjectSeriesSchemaRepository extends JpaRepository<WorkProjectSeriesSchema, UUID> {
    @Query("select w from WorkProjectSeriesSchema w where w.name in ?1")
    List<WorkProjectSeriesSchema> findByNameIn(Collection<String> names);

    @Query("select w from WorkProjectSeriesSchema w where w.workTaskType.knowledgeLevel.levelOrdinal = :knowledgeLevelOrdinal")
    Page<WorkProjectSeriesSchema> findByKnowledgeLevelOrdinal(@Param("knowledgeLevelOrdinal") Integer knowledgeLevelOrdinal, Pageable pageable);

    @EntityGraph(value = WorkProjectSeriesSchema.WORK_PROJECT_SERIES_SCHEMA_FIND_BY_SERVICE_PRODUCT_TYPE)
    List<WorkProjectSeriesSchema> findByWorkTaskTypeIn(Collection<WorkTaskType> workTaskTypes);

}