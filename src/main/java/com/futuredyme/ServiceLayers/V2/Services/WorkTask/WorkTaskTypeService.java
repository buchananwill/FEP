package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.ResourceRequirementItemRequest;
import com.futuredyme.Dto.WorkTaskTypeMatrix;
import com.futuredyme.Dto.WorkTaskTypeResourceRequirementPostRequest;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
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

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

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

    public WorkTaskTypeService(WorkTaskTypeRepository workTaskTypeRepository, KnowledgeDomainService knowledgeDomainService, KnowledgeLevelService knowledgeLevelService, ValidationTypeRepository validationTypeRepository,
                               WorkTaskTypeNameRepository workTaskTypeNameRepository, WorkTaskTypeMatrixHandler workTaskTypeMatrixHandler, AssetRoleTypeService assetRoleTypeService, ProviderRoleTypeService providerRoleTypeService) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.validationTypeRepository = validationTypeRepository;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
        this.workTaskTypeMatrixHandler = workTaskTypeMatrixHandler;
        this.assetRoleTypeService = assetRoleTypeService;
        this.providerRoleTypeService = providerRoleTypeService;
    }


    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreationFunction() {
        return (dto -> {
            String name = dto.getName();

            WorkTaskTypeName workTaskTypeName = findOrCreateName(name);
            KnowledgeDomain knowledgeDomain = Optional.ofNullable(dto.getKnowledgeDomain()).map(knowledgeDomainService::getOrCreateEntity).orElseThrow();
            KnowledgeLevel knowledgeLevel = Optional.ofNullable(dto.getKnowledgeLevel()).map(knowledgeLevelService::getOrCreateEntity).orElse(null);
            ValidationType validationType = Optional.ofNullable(dto.getDeliveryValidationTypeId()).flatMap(validationTypeRepository::findById).orElse(null);

            return new WorkTaskType(workTaskTypeName, knowledgeDomain, knowledgeLevel, validationType);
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


}
