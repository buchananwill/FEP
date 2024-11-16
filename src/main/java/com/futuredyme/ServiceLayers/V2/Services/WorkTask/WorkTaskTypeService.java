package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.ResourceRequirementItemRequest;
import com.futuredyme.Dto.SuitabilitySummaryDto;
import com.futuredyme.Dto.WorkTaskTypeMatrix;
import com.futuredyme.Dto.WorkTaskTypeResourceRequirementPostRequest;
import com.futuredyme.Dto.mapping.WorkTaskTypeMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeView;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewRepository;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.Specifications.WorkTaskTypeSpec;
import com.futuredyme.ServiceLayers.V2.Interfaces.NamedEntitySearch;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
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
public class WorkTaskTypeService extends AbstractBaseService<
        WorkTaskType,
        WorkTaskTypeDto,
        Long
        > implements NamedEntitySearch<WorkTaskType, WorkTaskTypeDto, Long> {

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final KnowledgeDomainService knowledgeDomainService;
    private final KnowledgeLevelService knowledgeLevelService;

    private final ValidationTypeRepository validationTypeRepository;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;
    private final WorkTaskTypeMatrixHandler workTaskTypeMatrixHandler;
    private final AssetRoleTypeService assetRoleTypeService;
    private final ProviderRoleTypeService providerRoleTypeService;
    private final WorkTaskTypeViewRepository workTaskTypeViewRepository;
    private final WorkTaskTypeMapper workTaskTypeMapper;

    public WorkTaskTypeService(WorkTaskTypeRepository workTaskTypeRepository, KnowledgeDomainService knowledgeDomainService, KnowledgeLevelService knowledgeLevelService, ValidationTypeRepository validationTypeRepository,
                               WorkTaskTypeNameRepository workTaskTypeNameRepository, WorkTaskTypeMatrixHandler workTaskTypeMatrixHandler, AssetRoleTypeService assetRoleTypeService, ProviderRoleTypeService providerRoleTypeService,
                               WorkTaskTypeViewRepository workTaskTypeViewRepository, WorkTaskTypeMapper workTaskTypeMapper) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.validationTypeRepository = validationTypeRepository;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
        this.workTaskTypeMatrixHandler = workTaskTypeMatrixHandler;
        this.assetRoleTypeService = assetRoleTypeService;
        this.providerRoleTypeService = providerRoleTypeService;
        this.workTaskTypeViewRepository = workTaskTypeViewRepository;
        this.workTaskTypeMapper = workTaskTypeMapper;
    }


    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreationFunction() {
        return (dto -> {
            String name = dto.getName();

            WorkTaskTypeName workTaskTypeName = findOrCreateName(name);
            KnowledgeDomain knowledgeDomain = Optional.ofNullable(dto.getKnowledgeDomain()).map(knowledgeDomainService::getOrCreateEntity).orElseThrow();
            KnowledgeLevel knowledgeLevel = Optional.ofNullable(dto.getKnowledgeLevel()).map(knowledgeLevelService::getOrCreateEntity).orElse(null);

            return new WorkTaskType(workTaskTypeName, knowledgeDomain, knowledgeLevel);
        });
    }

    @Override
    protected PatchFromDto<WorkTaskType, WorkTaskTypeDto> getPatchingFunction() {
        return (workTaskType, workTaskTypeDto) -> workTaskType;
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getRepository() {
        return workTaskTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkTaskType> getSpecificationExecutor() {
        return workTaskTypeRepository;
    }


    public @NotNull WorkTaskTypeName findOrCreateName(@NotNull String name) {
        return workTaskTypeNameRepository.findByName(name).orElseGet(() -> workTaskTypeNameRepository.save(new WorkTaskTypeName(name)));
    }

    @Transactional
    public List<WorkTaskTypeName> findOrCreateNames(@NotNull List<String> stringList) {
        List<WorkTaskTypeName> workTaskTypeNameList = workTaskTypeNameRepository.findByNameIn(stringList);
        Set<String> existsSet = workTaskTypeNameList.stream().map(WorkTaskTypeName::getName).collect(Collectors.toSet());
        List<WorkTaskTypeName> workTaskTypeNames = workTaskTypeNameRepository.saveAllAndFlush(stringList.stream().filter(str -> !existsSet.contains(str)).map(WorkTaskTypeName::new).toList());
        ArrayList<WorkTaskTypeName> responseList = new ArrayList<>(workTaskTypeNameList);
        responseList.addAll(workTaskTypeNames);
        return responseList;
    }



    @Override
    protected Specification<WorkTaskType> createSpecFromDto(WorkTaskTypeDto workTaskTypeDto) {
        Specification<WorkTaskType> spec = Specification.where(null);
        return spec
                .and(WorkTaskTypeSpec.hasKnowledgeLevelOrdinal(workTaskTypeDto.getKnowledgeLevelLevelOrdinal()))
                .and(WorkTaskTypeSpec.hasKnowledgeDomainName(workTaskTypeDto.getKnowledgeDomainName()))
                .and(WorkTaskTypeSpec.hasValidationTypeName(workTaskTypeDto.getDeliveryValidationTypeName()))
                .and(WorkTaskTypeSpec.hasName(workTaskTypeDto.getName()));
    }

    @Override
    public List<WorkTaskType> getEntitiesByNameLike(String typeNameLike) {
        return workTaskTypeRepository.findByName_NameLike(typeNameLike);
    }

    @Override
    public List<WorkTaskTypeDto> getDtoListByNameLike(String typeNameLike) {
        return getEntitiesByNameLike(typeNameLike).stream().map(WorkTaskType::convertToDto).toList();
    }

    public List<WorkTaskTypeNameDto> getNames() {
        return workTaskTypeNameRepository.findAll().stream().map(WorkTaskTypeNameDto::extract).toList();
    }

    public List<WorkTaskType> findWorkTaskTypes(WorkTaskTypeMatrix workTaskTypeMatrix) {
        List<WorkTaskTypeDto> crossProduct = getWorkTaskTypeCrossProduct(workTaskTypeMatrix);
        return getEntitiesFromDtoExampleList(crossProduct);
    }

    private @NotNull List<WorkTaskTypeDto> getWorkTaskTypeCrossProduct(WorkTaskTypeMatrix workTaskTypeMatrix) {
        List<KnowledgeDomainDto> list = workTaskTypeMatrixHandler.getKnowledgeDomainList(workTaskTypeMatrix).stream().map(KnowledgeDomain::convertToDto).toList();
        List<KnowledgeLevelDto> knowledgeLevelDtos = workTaskTypeMatrixHandler.getKnowledgeLevelDtos(workTaskTypeMatrix);
        return WorkTaskTypeMatrixHandler.generateWorkTaskTypeCrossProduct(workTaskTypeMatrix.getWorkTaskTypeNames(), list, knowledgeLevelDtos);
    }


    public List<WorkTaskType> getOrCreateWorkTaskTypes(WorkTaskTypeMatrix workTaskTypeMatrix) {
        List<KnowledgeDomainDto> knowledgeDomains = workTaskTypeMatrixHandler.getOrCreateKnowledgeDomains(workTaskTypeMatrix).stream().map(KnowledgeDomain::convertToDto).toList();
        List<KnowledgeLevelDto> knowledgeLevels = workTaskTypeMatrixHandler.getOrCreateKnowledgeLevels(workTaskTypeMatrix.getKnowledgeLevelSeriesDtoSet()).stream().map(KnowledgeLevel::convertToDto).toList();
        List<WorkTaskTypeDto> workTaskTypeDtos = WorkTaskTypeMatrixHandler.generateWorkTaskTypeCrossProduct(workTaskTypeMatrix.getWorkTaskTypeNames(), knowledgeDomains, knowledgeLevels);
        return workTaskTypeDtos.stream()
                .map(this::getOrCreateEntity)
                .toList();
    }


    /**
     * TODO: Reimplement this method without the WorkTaskTypeResourceRequirement intermediary.
     * */
    @Transactional
    public List<WorkTaskTypeDto> createResourceRequirements(WorkTaskTypeResourceRequirementPostRequest request) {
        List<WorkTaskType> workTaskTypes = getOrCreateWorkTaskTypes(request.workTaskTypeMatrix().getSetMatrix());

        List<ResourceRequirementItemRequest> resourceRequirementItemRequests = request.resourceRequirementItemRequests();
        for (ResourceRequirementItemRequest resourceRequirementItemRequest : resourceRequirementItemRequests) {
            Integer requiredNumber = resourceRequirementItemRequest.requiredNumber();
            AssetRoleType assetRoleType = Optional.ofNullable(resourceRequirementItemRequest.assetRoleTypeName()).map(name -> new AssetRoleTypeDto(null, name)).map(assetRoleTypeService::getOrCreateEntity).orElse(null);
            ProviderRoleType providerRoleType = Optional.ofNullable(resourceRequirementItemRequest.providerRoleTypeName()).map(name -> new ProviderRoleTypeDto(null, name)).map(providerRoleTypeService::getOrCreateEntity).orElse(null);
            for (WorkTaskType workTaskType : workTaskTypes) {
                List<ResourceRequirementItem> matchingItems = workTaskType.getResourceRequirementItems().stream()
                        .filter(rri -> rri.matchAssetRoleType(assetRoleType) && rri.matchProviderRoleType(providerRoleType))
                        .toList();
                if (matchingItems.size() < requiredNumber) {
                    for (int i = 0; i < requiredNumber; i++) {
                        workTaskType.addResourceRequirementItem(providerRoleType, assetRoleType);
                    }
                }
                // TODO: REMOVE ITEMS IF CURRENTLY TOO MANY!
            }
        }


        return toDtoList(workTaskTypes);

    }


    // TODO include delivery validation within this process.
    public Map<WorkTaskTypeViewId, WorkTaskType> getOrCreateFromViewId(Set<WorkTaskTypeViewId> collect) {

        List<WorkTaskTypeView> allById = workTaskTypeViewRepository.findAllById(collect);
        Map<WorkTaskTypeViewId, WorkTaskTypeView> existingWttMap = allById.stream().collect(Collectors.toMap(
                        WorkTaskTypeView::getId,
                        Function.identity()
                )
        );
        List<WorkTaskType> workTaskTypes = workTaskTypeRepository.findAllById(existingWttMap.values().stream().map(WorkTaskTypeView::getWorkTypeTypeId).collect(Collectors.toSet()));
        Map<Long, WorkTaskType> longWorkTaskTypeMap = MappingFunctions.mapIdsToEntities(workTaskTypes);

        // Pair up existing WTTs
        Map<WorkTaskTypeViewId, WorkTaskType> workTaskTypeMap = MappingFunctions.replaceValuesKeepKeys(
                existingWttMap,
                value -> longWorkTaskTypeMap.get(value.getWorkTypeTypeId())
        );

        // Filter and create new WTTs
        List<WorkTaskTypeViewId> newWorkTaskTypesNeeded = collect.stream()
                .filter(id -> !workTaskTypeMap.containsKey(id))
                .toList();
        Set<String> knowledgeDomainNames = newWorkTaskTypesNeeded.stream().map(WorkTaskTypeViewId::getKnowledgeDomainName).collect(Collectors.toSet());
        Set<String> knowledgeLevelNames = newWorkTaskTypesNeeded.stream().map(WorkTaskTypeViewId::getKnowledgeLevelName).collect(Collectors.toSet());
        Set<String> workTaskTypeNames = newWorkTaskTypesNeeded.stream().map(WorkTaskTypeViewId::getTaskTypeName).collect(Collectors.toSet());
        Map<String, KnowledgeDomain> nameToKdMap = knowledgeDomainService.getEntitiesByName(knowledgeDomainNames);
        Map<String, KnowledgeLevel> nameToKlMap = knowledgeLevelService.getEntitiesByName(knowledgeLevelNames);
        Map<String, WorkTaskTypeName> nameToWttnMap = MappingFunctions.getNameToEntityMap(workTaskTypeNameRepository.findByNameIn(workTaskTypeNames));
        Function<WorkTaskTypeViewId, WorkTaskType> viewIdToWttFunction = viewId -> {
            KnowledgeDomain knowledgeDomain = nameToKdMap.get(viewId.getKnowledgeDomainName());
            KnowledgeLevel knowledgeLevel = nameToKlMap.get(viewId.getKnowledgeLevelName());
            WorkTaskTypeName workTaskTypeName = nameToWttnMap.get(viewId.getTaskTypeName());
            return new WorkTaskType(workTaskTypeName, knowledgeDomain, knowledgeLevel);
        };

        Map<WorkTaskTypeViewId, WorkTaskType> viewIdsToNewWorkTaskType = newWorkTaskTypesNeeded.stream().collect(Collectors.toMap(
                Function.identity(),
                viewIdToWttFunction
        ));
        workTaskTypeRepository.saveAllAndFlush(viewIdsToNewWorkTaskType.values());

        // Collect together
        Map<WorkTaskTypeViewId, WorkTaskType> responseMap = new HashMap<>();
        responseMap.putAll(viewIdsToNewWorkTaskType);
        responseMap.putAll(workTaskTypeMap);
        return responseMap;
    }

    public WorkTaskType getWorkTaskType(SuitabilitySummaryDto viewId) {
        return getOrCreateFromViewId(Set.of(getWorkTaskTypeViewId(viewId))).values().stream().findFirst().orElseThrow();
    }

    public WorkTaskTypeViewId getWorkTaskTypeViewId(SuitabilitySummaryDto viewId) {
        return workTaskTypeMapper.toWorkTaskTypeViewId(viewId);
    }
}
