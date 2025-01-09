package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.ResourceRequirementItemSummaryDto;
import com.futuredyme.Dto.SuitabilitySummaryDto;
import com.futuredyme.Dto.mapping.ResourceRequirementItemSummaryMapper;
import com.futuredyme.Dto.mapping.WorkTypeMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.*;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTypeView;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTypeViewId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTypeViewRepository;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.Specifications.WorkTypeSpec;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.ResourceRequirementItemSummary;
import com.futuredyme.ServiceLayers.V3.BaseDtoService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkTypeService extends AbstractBaseService<
        WorkType,
        WorkTypeDto
        > implements  BaseDtoService<WorkTypeDto> {

    private final WorkTypeRepository workTypeRepository;

    private final KnowledgeDomainService knowledgeDomainService;
    private final KnowledgeLevelService knowledgeLevelService;

    private final ValidationTypeRepository validationTypeRepository;
    private final WorkTypeCategoryRepository workTypeCategoryRepository;
    private final AssetRoleTypeService assetRoleTypeService;
    private final ProviderRoleTypeService providerRoleTypeService;
    private final WorkTypeViewRepository workTypeViewRepository;
    private final WorkTypeMapper workTypeMapper;
    private final ResourceRequirementItemSummaryMapper resourceRequirementItemSummaryMapper;

    public WorkTypeService(WorkTypeRepository workTypeRepository, KnowledgeDomainService knowledgeDomainService, KnowledgeLevelService knowledgeLevelService, ValidationTypeRepository validationTypeRepository,
                           WorkTypeCategoryRepository workTypeCategoryRepository, AssetRoleTypeService assetRoleTypeService, ProviderRoleTypeService providerRoleTypeService,
                           WorkTypeViewRepository workTypeViewRepository, WorkTypeMapper workTypeMapper,
                           ResourceRequirementItemSummaryMapper resourceRequirementItemSummaryMapper) {
        this.workTypeRepository = workTypeRepository;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.validationTypeRepository = validationTypeRepository;
        this.workTypeCategoryRepository = workTypeCategoryRepository;
        this.assetRoleTypeService = assetRoleTypeService;
        this.providerRoleTypeService = providerRoleTypeService;
        this.workTypeViewRepository = workTypeViewRepository;
        this.workTypeMapper = workTypeMapper;
        this.resourceRequirementItemSummaryMapper = resourceRequirementItemSummaryMapper;
    }


    @Override
    protected Function<WorkTypeDto, WorkType> getEntityCreationFunction() {
        return (dto -> {
            String name = dto.getName();

            WorkTypeCategory workTypeCategory = findOrCreateName(name);
            KnowledgeDomain knowledgeDomain = Optional.ofNullable(dto.getKnowledgeDomain()).map(knowledgeDomainService::getOrCreateEntity).orElseThrow();
            KnowledgeLevel knowledgeLevel = Optional.ofNullable(dto.getKnowledgeLevel()).map(knowledgeLevelService::getOrCreateEntity).orElse(null);

            return new WorkType(workTypeCategory, knowledgeDomain, knowledgeLevel);
        });
    }

    @Override
    protected PatchFromDto<WorkType, WorkTypeDto> getPatchingFunction() {
        return (workType, workTypeDto) -> workType;
    }

    @Override
    protected JpaRepository<WorkType, Long> getRepository() {
        return workTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkType> getSpecificationExecutor() {
        return workTypeRepository;
    }


    public @NotNull WorkTypeCategory findOrCreateName(@NotNull String name) {
        return workTypeCategoryRepository.findByName(name).orElseGet(() -> workTypeCategoryRepository.save(new WorkTypeCategory(name)));
    }

    @Transactional
    public List<WorkTypeCategory> findOrCreateNames(@NotNull List<String> stringList) {
        List<WorkTypeCategory> workTypeCategoryList = workTypeCategoryRepository.findByNameIn(stringList);
        Set<String> existsSet = workTypeCategoryList.stream().map(WorkTypeCategory::getName).collect(Collectors.toSet());
        List<WorkTypeCategory> workTypeCategories = workTypeCategoryRepository.saveAllAndFlush(stringList.stream().filter(str -> !existsSet.contains(str)).map(WorkTypeCategory::new).toList());
        ArrayList<WorkTypeCategory> responseList = new ArrayList<>(workTypeCategoryList);
        responseList.addAll(workTypeCategories);
        return responseList;
    }



    @Override
    protected Specification<WorkType> createSpecFromDto(WorkTypeDto workTypeDto) {
        Specification<WorkType> spec = Specification.where(null);
        return spec
                .and(WorkTypeSpec.hasKnowledgeLevelOrdinal(workTypeDto.getKnowledgeLevelLevelOrdinal()))
                .and(WorkTypeSpec.hasKnowledgeLevelName(workTypeDto.getKnowledgeLevelName()))
                .and(WorkTypeSpec.hasKnowledgeDomainName(workTypeDto.getKnowledgeDomainName()))
                .and(WorkTypeSpec.hasName(workTypeDto.getName()));
    }
    public List<WorkTypeCategoryDto> getNames() {
        return workTypeCategoryRepository.findAll().stream().map(WorkTypeCategoryDto::extract).toList();
    }


    public Map<WorkTypeViewId, WorkType> getOrCreateFromViewId(Set<WorkTypeViewId> collect) {

        List<WorkTypeView> allById = workTypeViewRepository.findAllById(collect);
        Map<WorkTypeViewId, WorkTypeView> existingWttMap = allById.stream().collect(Collectors.toMap(
                        WorkTypeView::getId,
                        Function.identity()
                )
        );
        List<WorkType> workTypes = workTypeRepository.findAllById(existingWttMap.values().stream().map(WorkTypeView::getWorkTypeTypeId).collect(Collectors.toSet()));
        Map<Long, WorkType> longWorkTaskTypeMap = MappingFunctions.mapIdsToEntities(workTypes);


        // Pair up existing WTTs
        Map<WorkTypeViewId, WorkType> workTaskTypeMap = existingWttMap.entrySet()
                .stream()
                .filter(entry -> longWorkTaskTypeMap.containsKey(entry.getValue().getWorkTypeTypeId()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> ((Function<WorkTypeView, WorkType>) value -> longWorkTaskTypeMap.get(value.getWorkTypeTypeId())).apply(entry.getValue())
                ));

        // Filter and create new WTTs
        List<WorkTypeViewId> newWorkTaskTypesNeeded = collect.stream()
                .filter(id -> !workTaskTypeMap.containsKey(id))
                .toList();
        Set<String> knowledgeDomainNames = newWorkTaskTypesNeeded.stream().map(WorkTypeViewId::getKnowledgeDomainName).collect(Collectors.toSet());
        Set<String> knowledgeLevelNames = newWorkTaskTypesNeeded.stream().map(WorkTypeViewId::getKnowledgeLevelName).collect(Collectors.toSet());
        Set<String> workTaskTypeNames = newWorkTaskTypesNeeded.stream().map(WorkTypeViewId::getTaskTypeName).collect(Collectors.toSet());
        Map<String, KnowledgeDomain> nameToKdMap = knowledgeDomainService.getEntitiesByName(knowledgeDomainNames);
        Map<String, KnowledgeLevel> nameToKlMap = knowledgeLevelService.getEntitiesByName(knowledgeLevelNames);
        Map<String, WorkTypeCategory> nameToWttnMap = MappingFunctions.getNameToEntityMap(workTypeCategoryRepository.findByNameIn(workTaskTypeNames));
        Function<WorkTypeViewId, WorkType> viewIdToWttFunction = viewId -> {
            KnowledgeDomain knowledgeDomain = nameToKdMap.get(viewId.getKnowledgeDomainName());
            KnowledgeLevel knowledgeLevel = nameToKlMap.get(viewId.getKnowledgeLevelName());
            WorkTypeCategory workTypeCategory = nameToWttnMap.get(viewId.getTaskTypeName());
            return new WorkType(workTypeCategory, knowledgeDomain, knowledgeLevel);
        };

        Map<WorkTypeViewId, WorkType> viewIdsToNewWorkTaskType = newWorkTaskTypesNeeded.stream().collect(Collectors.toMap(
                Function.identity(),
                viewIdToWttFunction
        ));
        workTypeRepository.saveAllAndFlush(viewIdsToNewWorkTaskType.values());

        // Collect together
        Map<WorkTypeViewId, WorkType> responseMap = new HashMap<>();
        responseMap.putAll(viewIdsToNewWorkTaskType);
        responseMap.putAll(workTaskTypeMap);
        return responseMap;
    }

    @Transactional
    public List<WorkTypeDto> createWithResourceRequirementItemSummaries(List<ResourceRequirementItemSummaryDto> dtoList) {
        Set<String> providerRoleTypeNameSet = dtoList.stream().map(ResourceRequirementItemSummaryDto::providerRoleTypeName).collect(Collectors.toSet());
        Set<String> assetRoleTypeNameSet = dtoList.stream().map(ResourceRequirementItemSummaryDto::assetRoleTypeName).collect(Collectors.toSet());
        Map<String, ProviderRoleType> providerRoleTypeMap = MappingFunctions.getNameToEntityMap(providerRoleTypeService.findByName(providerRoleTypeNameSet));
        Map<String, AssetRoleType> assetRoleTypeMap = MappingFunctions.getNameToEntityMap(assetRoleTypeService.findByName(assetRoleTypeNameSet));
        Map<WorkTypeViewId, List<ResourceRequirementItemSummary>> taskTypeViewIdListMap = dtoList.stream().map(resourceRequirementItemSummaryMapper::toEntity).collect(Collectors.groupingBy(ResourceRequirementItemSummary::getWorkTypeViewId));
        Map<WorkTypeViewId, WorkType> viewIdToWorkTaskType = getOrCreateFromViewId(taskTypeViewIdListMap.keySet());
        Map<WorkType, List<ResourceRequirementItemSummary>> workTaskTypeListMap = MappingFunctions.joinMapsOnCommonKey(viewIdToWorkTaskType, taskTypeViewIdListMap);
        workTaskTypeListMap.forEach((wtt, rriList) -> {
            rriList.forEach(rri -> wtt.addResourceRequirementItem(providerRoleTypeMap.get(rri.getProviderRoleTypeName()), assetRoleTypeMap.get(rri.getAssetRoleTypeName())));
        });
        workTypeRepository.flush();
        return workTaskTypeListMap.keySet().stream().map(workTypeMapper::toDto).toList();
    }

    public WorkType getWorkTaskType(SuitabilitySummaryDto viewId) {
        return getOrCreateFromViewId(Set.of(getWorkTaskTypeViewId(viewId))).values().stream().findFirst().orElseThrow();
    }

    public WorkTypeViewId getWorkTaskTypeViewId(SuitabilitySummaryDto viewId) {
        return workTypeMapper.toWorkTypeViewId(viewId);
    }
}
