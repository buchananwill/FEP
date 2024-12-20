package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;


public interface WorkProjectSeriesSchemaRepository extends JpaRepository<WorkProjectSeriesSchema, Long>, JpaSpecificationExecutor<WorkProjectSeriesSchema> {
    @Query("select w from WorkProjectSeriesSchema w where w.name in ?1")
    List<WorkProjectSeriesSchema> findByNameIn(Collection<String> names);

    @Query("select w from WorkProjectSeriesSchema w where w.workTaskType.knowledgeLevel.levelOrdinal = :knowledgeLevelOrdinal")
    Page<WorkProjectSeriesSchema> findByKnowledgeLevelOrdinal(@Param("knowledgeLevelOrdinal") Integer knowledgeLevelOrdinal, Pageable pageable);

    @EntityGraph(value = WorkProjectSeriesSchema.CAMEL_CASE, type = EntityGraph.EntityGraphType.LOAD)
    List<WorkProjectSeriesSchema> findByWorkTaskTypeIn(Collection<WorkTaskType> workTaskTypes);

    @EntityGraph(WorkProjectSeriesSchema.CAMEL_CASE)
    @Override
    @NotNull
    List<WorkProjectSeriesSchema> findAllById(@NotNull Iterable<Long> longs);

    @EntityGraph(WorkProjectSeriesSchema.CAMEL_CASE)
    @Override
    @NotNull
    Optional<WorkProjectSeriesSchema> findById(@NotNull Long aLong);

    @Override
    @NotNull
    @EntityGraph(WorkProjectSeriesSchema.CAMEL_CASE)
    List<WorkProjectSeriesSchema> findAll();

    @Query("select w from WorkProjectSeriesSchema w where w.id in ?1 order by w.userToProviderRatio")
    WorkProjectSeriesSchemaInfo findByIdInOrderByUserToProviderRatioAsc(Collection<Long> ids);

    Stream<WorkProjectSeriesSchemaUserToProviderRatio> findDistinctByIdInOrderByUserToProviderRatioAsc(Collection<Long> ids);
}