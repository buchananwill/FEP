package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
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
import java.util.stream.Stream;


public interface WorkSchemaRepository extends JpaRepository<WorkSchema, Long>, JpaSpecificationExecutor<WorkSchema> {
    @Query("select w from WorkSchema w where w.name in ?1")
    List<WorkSchema> findByNameIn(Collection<String> names);

    @Query("select w from WorkSchema w where w.workType.knowledgeLevel.levelOrdinal = :knowledgeLevelOrdinal")
    Page<WorkSchema> findByKnowledgeLevelOrdinal(@Param("knowledgeLevelOrdinal") Integer knowledgeLevelOrdinal, Pageable pageable);

    @EntityGraph(WorkSchema.CAMEL_CASE)
    @Override
    @NotNull
    List<WorkSchema> findAllById(@NotNull Iterable<Long> longs);

    @EntityGraph(WorkSchema.CAMEL_CASE)
    @Override
    @NotNull
    Optional<WorkSchema> findById(@NotNull Long aLong);

    @Override
    @NotNull
    @EntityGraph(WorkSchema.CAMEL_CASE)
    List<WorkSchema> findAll();

    @Query("select w from WorkSchema w where w.id in ?1 order by w.userToProviderRatio")
    WorkSchemaInfo findByIdInOrderByUserToProviderRatioAsc(Collection<Long> ids);

    Stream<WorkSchemaUserToProviderRatio> findDistinctByIdInOrderByUserToProviderRatioAsc(Collection<Long> ids);
}