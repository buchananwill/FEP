package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


public interface WorkTaskTypeRepository extends JpaRepository<WorkTaskType, Long> {
    List<WorkTaskType> findByIdIn(Collection<Long> ids);

    @Override
    Optional<WorkTaskType> findById(Long aLong);

    @NotNull
    default Map<Long, WorkTaskType> getLongWorkTaskTypeMap(List<WorkProjectSeriesSchemaDto> schemaDtos) {
        return schemaDtos.stream()
                .map(WorkProjectSeriesSchemaDto::workTaskType)
                .map(WorkTaskTypeDto::getId)
                .distinct()
                .map(this::getReferenceById)
                .collect(Collectors.toMap(
                        WorkTaskType::getId,
                        Function.identity()
                ));
    }

    List<WorkTaskType> findByServiceCategory_IdAndKnowledgeLevel_LevelOrdinalOrderByNameAsc(Long id, Integer levelOrdinal);

    List<WorkTaskType> findByKnowledgeLevelIn(Collection<KnowledgeLevel> knowledgeLevels);



    WorkTaskType findByName(String name);

    List<WorkTaskType> findByNameLikeIgnoreCase(String name);

    List<WorkTaskType> findByServiceCategory_Id(Long id);

}