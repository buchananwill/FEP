package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.mapping.ResourceRequirementItemMapper;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Dto.ResourceRequirementItemDto;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Function;

@Service
public class ResourceRequirementItemService extends AbstractBaseService<ResourceRequirementItem, ResourceRequirementItemDto, Long> {


    private final ProviderRoleTypeService providerRoleTypeService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final ResourceRequirementItemRepository resourceRequirementItemRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final ResourceRequirementItemMapper resourceRequirementItemMapper;

    public ResourceRequirementItemService(ProviderRoleTypeService providerRoleTypeService, AssetRoleTypeService assetRoleTypeService, ResourceRequirementItemRepository resourceRequirementItemRepository, WorkTaskTypeRepository workTaskTypeRepository, ResourceRequirementItemMapper resourceRequirementItemMapper) {
        super();
        this.providerRoleTypeService = providerRoleTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.resourceRequirementItemRepository = resourceRequirementItemRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.resourceRequirementItemMapper = resourceRequirementItemMapper;
    }

    @Override
    protected Function<ResourceRequirementItemDto, ResourceRequirementItem> getEntityCreationFunction() {
        return (resourceRequirementItemDto -> {
            Optional<WorkTaskType> workTaskTypeOptional = workTaskTypeRepository.findById(resourceRequirementItemDto.workTaskTypeId());
            if (workTaskTypeOptional.isEmpty()) throw new IllegalArgumentException("Could not find WorkTaskType for supplied ID to create requirement");
            ProviderRoleType providerRoleType = Optional.ofNullable(resourceRequirementItemDto.providerRoleType()).map(providerRoleTypeService::getOrCreateEntity).orElse(null);
            AssetRoleType assetRoleType = Optional.ofNullable(resourceRequirementItemDto.assetRoleType()).map(assetRoleTypeService::getOrCreateEntity).orElse(null);
            return workTaskTypeOptional.get().addResourceRequirementItem(providerRoleType, assetRoleType);
        });
    }

    @Override
    protected PatchFromDto<ResourceRequirementItem, ResourceRequirementItemDto> getPatchingFunction() {

        return ((resourceRequirementItem, resourceRequirementItemDto) -> {
//            return resourceRequirementItemMapper.partialUpdate(resourceRequirementItemDto, resourceRequirementItem);

            super.applyUpdate(
                    resourceRequirementItemDto::providerRoleType,
                    providerRoleTypeService::getOrCreateEntity,
                    resourceRequirementItem::setProviderRoleType,
                    null
            );

            super.applyUpdate(
                    resourceRequirementItemDto::assetRoleType,
                    assetRoleTypeService::getOrCreateEntity,
                    resourceRequirementItem::setAssetRoleType,
                    null
            );
            return resourceRequirementItem;

        });
    }

    @Override
    protected Specification<ResourceRequirementItem> createSpecFromDto(ResourceRequirementItemDto resourceRequirementItemDto) {
        Optional<String> assetRoleTypeName = Optional.ofNullable(resourceRequirementItemDto.assetRoleType()).map(HasName::getName);
        Optional<String> providerRoleTypeName = Optional.ofNullable(resourceRequirementItemDto.providerRoleType()).map(HasName::getName);


        Specification<ResourceRequirementItem> providerRoleTypeNameSpec = SpecificationUtils.createSpecificationWithOptional(root -> root.get("providerRoleType").get("name"), providerRoleTypeName);
        Specification<ResourceRequirementItem> workTaskTypeId = SpecificationUtils.createSpecification(root -> root.get("workTaskType").get("id"), resourceRequirementItemDto.workTaskTypeId());
        Specification<ResourceRequirementItem> assetRoleTypeNameSpec = SpecificationUtils.createSpecificationWithOptional(root -> root.get("assetRoleType").get("name"), assetRoleTypeName);

        return providerRoleTypeNameSpec.and(assetRoleTypeNameSpec).and(workTaskTypeId);
    }

    @Override
    protected JpaRepository<ResourceRequirementItem, Long> getRepository() {
        return resourceRequirementItemRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ResourceRequirementItem> getSpecificationExecutor() {
        return resourceRequirementItemRepository;
    }

}
