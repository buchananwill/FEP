package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.ResourceRequirementItemRequest;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItemDto;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Service
public class ResourceRequirementItemService extends AbstractBaseService<ResourceRequirementItem, ResourceRequirementItemDto, Long> {


    private final ProviderRoleTypeService providerRoleTypeService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final ResourceRequirementItemRepository resourceRequirementItemRepository;

    public ResourceRequirementItemService(ProviderRoleTypeService providerRoleTypeService, AssetRoleTypeService assetRoleTypeService, ResourceRequirementItemRepository resourceRequirementItemRepository) {
        super();
        this.providerRoleTypeService = providerRoleTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.resourceRequirementItemRepository = resourceRequirementItemRepository;
    }

    @Override
    protected Function<ResourceRequirementItemDto, ResourceRequirementItem> getEntityCreationFunction() {
        return (resourceRequirementItemDto -> {
            ProviderRoleType providerRoleType = Optional.ofNullable(resourceRequirementItemDto.providerRoleType()).map(providerRoleTypeService::getOrCreateEntity).orElse(null);
            AssetRoleType assetRoleType = Optional.ofNullable(resourceRequirementItemDto.assetRoleType()).map(assetRoleTypeService::getOrCreateEntity).orElse(null);
            return new ResourceRequirementItem(providerRoleType, assetRoleType, resourceRequirementItemDto.numberRequired());
        });
    }

    @Override
    protected PatchFromDto<ResourceRequirementItem, ResourceRequirementItemDto> getPatchingFunction() {
        return ((resourceRequirementItem, resourceRequirementItemDto) -> {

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

            applyUpdate(
                    resourceRequirementItemDto::numberRequired,
                    Function.identity(),
                    resourceRequirementItem::setNumberRequired,
                    resourceRequirementItem.getNumberRequired()
            );
            return resourceRequirementItem;
        });
    }

    @Override
    protected Specification<ResourceRequirementItem> createSpecFromDto(ResourceRequirementItemDto resourceRequirementItemDto) {
        Optional<String> assetRoleTypeName = Optional.ofNullable(resourceRequirementItemDto.assetRoleType()).map(HasName::getName);
        Optional<String> providerRoleTypeName = Optional.ofNullable(resourceRequirementItemDto.providerRoleType()).map(HasName::getName);
        Integer numberRequired = resourceRequirementItemDto.numberRequired();
        Specification<ResourceRequirementItem> providerRoleTypeNameSpec = SpecificationUtils.createSpecificationWithOptional(root -> root.get("providerRoleType").get("name"), providerRoleTypeName);
        Specification<ResourceRequirementItem> assetRoleTypeNameSpec = SpecificationUtils.createSpecificationWithOptional(root -> root.get("assetRoleType").get("name"), assetRoleTypeName);
        Specification<ResourceRequirementItem> numberRequiredSpec = SpecificationUtils.createSpecification(root -> root.get("numberRequired"), numberRequired);
        return providerRoleTypeNameSpec.and(assetRoleTypeNameSpec).and(numberRequiredSpec);
    }

    @Override
    protected JpaRepository<ResourceRequirementItem, Long> getRepository() {
        return resourceRequirementItemRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ResourceRequirementItem> getSpecificationExecutor() {
        return resourceRequirementItemRepository;
    }

    public ResourceRequirementItem create(ResourceRequirementItemRequest resourceRequirementItemRequest) {
        ResourceRequirementItemDto resourceRequirementItemDto = getResourceRequirementItemDto(resourceRequirementItemRequest);
        return getEntityCreationFunction().apply(resourceRequirementItemDto);
    }

    private static @NotNull ResourceRequirementItemDto getResourceRequirementItemDto(ResourceRequirementItemRequest resourceRequirementItemRequest) {
        return new ResourceRequirementItemDto(
                null,
                Optional.ofNullable(resourceRequirementItemRequest.providerRoleTypeName()).map(name -> new ProviderRoleTypeDto(null, name)).orElse(null),
                Optional.ofNullable(resourceRequirementItemRequest.assetRoleTypeName()).map(name -> new AssetRoleTypeDto(null, name)).orElse(null),
                resourceRequirementItemRequest.requiredNumber(),
                null
        );
    }

    public List<ResourceRequirementItem> getEntitiesByItemRequest(ResourceRequirementItemRequest resourceRequirementItemRequest) {
        ResourceRequirementItemDto resourceRequirementItemDto = getResourceRequirementItemDto(resourceRequirementItemRequest);
        return getEntitiesFromDtoExampleList(List.of(resourceRequirementItemDto));
    }
}
