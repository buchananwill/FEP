package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface WorkTypeRepository extends EntityGraphJpaRepository<WorkType, Long>, EntityGraphJpaSpecificationExecutor<WorkType> {

    List<WorkType> findByWorkProjectSeriesSchemaIdList(List<UUID> idList);

    @Override
    @NotNull
    Optional<WorkType> findById(@NotNull Long aLong);

    @Override
    @NotNull
    @EntityGraph(WorkType.CAMEL_CASE)
    List<WorkType> findAllById(@NotNull Iterable<Long> longs);

    boolean existsByWorkTypeCategory_Name(String name);

    List<WorkType> findByWorkTypeCategory_NameIn(Collection<String> names);

        List<WorkType> findByWorkTypeCategory_NameLike(String name);

    List<WorkType> findByKnowledgeDomain_Id(Long id);

}