package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleItemRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesSchemaBundleRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeLevelService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkSeriesSchemaBundleService extends AbstractCollectionBatchService<
        WorkSeriesSchemaBundle,
        WorkSeriesSchemaBundleDto,
        WorkSeriesBundleItem,
        WorkProjectSeriesSchema,
        UUID,
        WorkSeriesBundleItemDto
        > {


    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;

    private final WorkSeriesBundleItemRepository workSeriesBundleItemRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final KnowledgeLevelService knowledgeLevelService;

    public WorkSeriesSchemaBundleService(WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository, WorkSeriesBundleItemRepository workSeriesBundleItemRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, KnowledgeLevelService knowledgeLevelService) {
        this.workSeriesSchemaBundleRepository = workSeriesSchemaBundleRepository;
        this.workSeriesBundleItemRepository = workSeriesBundleItemRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.knowledgeLevelService = knowledgeLevelService;
    }

    @Override
    protected JpaRepository<WorkSeriesSchemaBundle, UUID> getRepository() {
        return workSeriesSchemaBundleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSeriesSchemaBundle> getSpecificationExecutor() {
        return workSeriesSchemaBundleRepository;
    }

    @Override
    protected Specification<WorkSeriesSchemaBundle> createSpecFromDto(WorkSeriesSchemaBundleDto workSeriesSchemaBundleDto) {
        Specification<WorkSeriesSchemaBundle> completeSpec =
                Optional.ofNullable(workSeriesSchemaBundleDto.getKnowledgeLevel())
                .map(kl -> {
                    Integer levelOrdinal = kl.getLevelOrdinal();
                    Long serviceCategoryId = kl.getServiceCategoryId();
                    Specification<WorkSeriesSchemaBundle> specificationLevelOrdinal = SpecificationUtils.createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), levelOrdinal);
                    Specification<WorkSeriesSchemaBundle> specificationServiceCategoryId = SpecificationUtils.createSpecification(root -> root.get("knowledgeLevel").get("serviceCategory").get("id"), serviceCategoryId);
                    return specificationLevelOrdinal.and(specificationServiceCategoryId);
                })
                .orElse(SpecificationUtils.createSpecification(workSeriesSchemaBundleRoot -> workSeriesSchemaBundleRoot.get("id"), null));


        List<String> stringUuidList = workSeriesSchemaBundleDto.getWorkProjectSeriesSchemaIds();
        List<UUID> uuidList;
        if (stringUuidList != null) {
            uuidList = stringUuidList.stream().map(UUID::fromString).toList();
            Specification<WorkSeriesBundleItem> itemSpec = getWorkSeriesBundleItemSchemaIdSpecification(uuidList);
            Set<UUID> collect = workSeriesBundleItemRepository.findAll(itemSpec).stream().map(WorkSeriesBundleItem::getWorkSeriesSchemaBundle).map(WorkSeriesSchemaBundle::getId).collect(Collectors.toSet());
            Specification<WorkSeriesSchemaBundle> specificationIn = SpecificationUtils.createSpecificationIn(ID_PATH_FUNCTION, collect);
            completeSpec = completeSpec.and(specificationIn);
        }
        return completeSpec;
    }

    @NotNull
    public static Specification<WorkSeriesBundleItem> getWorkSeriesBundleItemSchemaIdSpecification(List<UUID> uuidList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("workProjectSeriesSchema").get("id"), uuidList);
    }

    @Override
    protected Function<WorkSeriesSchemaBundleDto, WorkSeriesSchemaBundle> getEntityCreationWithoutItemsFunction() {
        return (workSeriesSchemaBundleDto -> {
            KnowledgeLevel knowledgeLevel = knowledgeLevelService.getOrCreateEntity(workSeriesSchemaBundleDto.getKnowledgeLevel());
            WorkSeriesSchemaBundle workSeriesSchemaBundle = new WorkSeriesSchemaBundle(workSeriesSchemaBundleDto.getName());
            workSeriesSchemaBundle.setKnowledgeLevel(knowledgeLevel);
            workSeriesSchemaBundle.setId(workSeriesSchemaBundleDto.getId());
            return workSeriesSchemaBundle;
        });
    }

    @Override
    protected JpaRepository<WorkSeriesBundleItem, Long> getItemRepository() {
        return workSeriesBundleItemRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getEntityReferencedRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSeriesBundleItem> getItemExecutor() {
        return workSeriesBundleItemRepository;
    }

    @Override
    protected Specification<WorkSeriesBundleItem> getCollectionIdItemSpecification(List<UUID> idList) {
        return SpecificationUtils.createSpecificationIn(workSeriesBundleItemRoot -> workSeriesBundleItemRoot.get("workSeriesSchemaBundle").get("id"), idList);
    }

    @Override
    protected BiFunction<WorkSeriesSchemaBundle, WorkProjectSeriesSchema, WorkSeriesBundleItem> getCollectionElementItemMapper() {
        return (WorkSeriesBundleItem::new);
    }

    @Override
    protected PatchFromDto<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleDto> getPutEntityItselfFunction() {
        return ((workSeriesSchemaBundle, workSeriesSchemaBundleDto) -> {
            if (!workSeriesSchemaBundle.getName().equals(workSeriesSchemaBundleDto.getName())) {
                workSeriesSchemaBundle.setName(workSeriesSchemaBundleDto.getName());
            }
            return workSeriesSchemaBundle;
        });
    }

    @Override
    protected Function<Map<WorkSeriesSchemaBundle, List<WorkSeriesBundleItem>>, List<WorkSeriesSchemaBundleDto>> getMapToDtoListFunction() {
        return (workSeriesSchemaBundleListMap -> workSeriesSchemaBundleListMap.keySet()
                .stream()
                .map(workSeriesSchemaBundle -> new WorkSeriesSchemaBundleDto(
                        workSeriesSchemaBundle.getId(),
                        workSeriesSchemaBundle.getName(),
                        workSeriesSchemaBundleListMap.get(workSeriesSchemaBundle).stream().map(workSeriesBundleItem -> workSeriesBundleItem.getWorkProjectSeriesSchema().getId()).map(UUID::toString).toList(),
                        workSeriesSchemaBundleListMap.get(workSeriesSchemaBundle).stream().map(item -> new WorkSeriesBundleItemDto(
                                item.getId(),
                                item.getPriorityFactor(),
                                item.getWorkProjectSeriesSchema().getId(),
                                item.getWorkSeriesSchemaBundle().getId()
                        )).toList(),
                        workSeriesSchemaBundle.getKnowledgeLevel().convertToDto()
                )).toList());
    }

    @Transactional
    public List<WorkSeriesSchemaBundleDto> getBundlesByItemSchemaIdList(List<UUID> schemaIdList) {
        List<WorkSeriesBundleItem> byWorkProjectSeriesSchemaIdIn = workSeriesBundleItemRepository.findByWorkProjectSeriesSchema_IdIn(schemaIdList);
        return byWorkProjectSeriesSchemaIdIn.stream().collect(Collectors.groupingBy(
                WorkSeriesBundleItem::getWorkSeriesSchemaBundle
        )).entrySet().stream().map(WorkSeriesSchemaBundleDto::extract).toList();
    }
}
