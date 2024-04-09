package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Dto.Generic.Primary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Repositories.Interface.NameSearchRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


public interface WorkTaskTypeRepository extends JpaRepository<WorkTaskType, Long>, JpaSpecificationExecutor<WorkTaskType>, NameSearchRepository<WorkTaskType, Long> {


    @Override
    @NotNull
    Optional<WorkTaskType> findById(@NotNull Long aLong);

    @NotNull
    default Map<Long, WorkTaskType> getLongWorkTaskTypeMap(List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtoList) {
        return workProjectSeriesSchemaDtoList.stream()
                .map(WorkProjectSeriesSchemaDto::workTaskType)
                .map(WorkTaskTypeDto::getId)
                .distinct()
                .map(this::getReferenceById)
                .collect(Collectors.toMap(
                        WorkTaskType::getId,
                        Function.identity()
                ));
    }

    List<WorkTaskType> findByKnowledgeLevel_LevelOrdinalOrderByNameAsc(Integer levelOrdinal);

    List<WorkTaskType> findByKnowledgeLevelIn(Collection<KnowledgeLevel> knowledgeLevels);



    WorkTaskType findByName(String name);

    List<WorkTaskType> findByNameLikeIgnoreCase(String name);



}