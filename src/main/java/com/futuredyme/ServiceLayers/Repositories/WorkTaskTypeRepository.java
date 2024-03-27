package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkProjectSeriesSchemaDto;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecification;


public interface WorkTaskTypeRepository extends JpaRepository<WorkTaskType, Long>, JpaSpecificationExecutor<WorkTaskType> {

    static Specification<WorkTaskType> hasServiceCategoryId(Long id) {
        return createSpecification((root -> root.get("serviceCategory").get("id")), id);
    }

    static Specification<WorkTaskType> hasKnowledgeDomainId(Long id) {
        return createSpecification(root -> root.get("knowledgeDomain").get("id"), id);
    }
    static Specification<WorkTaskType> hasKnowledgeLevelOrdinal(Integer levelOrdinal) {
        return createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), levelOrdinal);
    }
    static Specification<WorkTaskType> hasValidationTypeId(Long id) {
        return createSpecification(root -> root.get("validationType").get("id"), id);
    }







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

    List<WorkTaskType> findByServiceCategory_IdAndKnowledgeLevel_LevelOrdinalOrderByNameAsc(Long id, Integer levelOrdinal);

    List<WorkTaskType> findByKnowledgeLevelIn(Collection<KnowledgeLevel> knowledgeLevels);



    WorkTaskType findByName(String name);

    List<WorkTaskType> findByNameLikeIgnoreCase(String name);

    List<WorkTaskType> findByServiceCategory_Id(Long id);

}