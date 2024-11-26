package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface WorkTaskTypeRepository extends EntityGraphJpaRepository<WorkTaskType, Long>, EntityGraphJpaSpecificationExecutor<WorkTaskType> {

    List<WorkTaskType> findByWorkProjectSeriesSchemaIdList(List<UUID> idList);

    @Override
    @NotNull
    Optional<WorkTaskType> findById(@NotNull Long aLong);

    @Override
    @NotNull
    @EntityGraph(WorkTaskType.CAMEL_CASE)
    List<WorkTaskType> findAllById(@NotNull Iterable<Long> longs);

    boolean existsByName_Name(String name);

    List<WorkTaskType> findByName_NameIn(Collection<String> names);

        List<WorkTaskType> findByName_NameLike(String name);

    List<WorkTaskType> findByKnowledgeDomain_Id(Long id);

    @Query("select count(distinct w) from WorkTaskType w where w.assetClassificationSetId is not null")
    long countDistinctByAssetClassificationSetIdNotNull();

    @Query("select count(distinct w) from WorkTaskType w where w.partyClassificationSetId is not null")
    long countDistinctByPartyClassificationSetIdNotNull();

    @Query("""
            SELECT MAX(wttai.workTaskTypeIndex)
            FROM WorkTaskType w
            join WorkTaskTypeAreaIndex wttai
            on wttai.id = w.id
            """)
    Integer findMaxIndex();
}