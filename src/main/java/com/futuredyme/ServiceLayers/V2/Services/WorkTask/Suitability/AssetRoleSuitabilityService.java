package com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.ServiceLayers.Repositories.AssetRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleTypeRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class AssetRoleSuitabilityService extends AbstractTriIntersectionService<
        AssetRoleTypeWorkTaskTypeSuitability,
        AssetRoleTypeWorkTaskTypeSuitabilityDto,
        Asset,
        Long,
        WorkTaskType,
        Long,
        AssetRoleType,
        Long
        > {

    private final AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final AssetRoleTypeRepository assetRoleTypeRepository;

    private final AssetRepository assetRepository;

    public AssetRoleSuitabilityService(AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository, WorkTaskTypeRepository workTaskTypeRepository, AssetRoleTypeRepository assetRoleTypeRepository, AssetRepository assetRepository) {
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleWorkTaskSuitabilityRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.assetRoleTypeRepository = assetRoleTypeRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    protected PatchFromDto<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleTypeWorkTaskTypeSuitabilityDto> getPatchingFunction() {
        return (assetRoleTypeWorkTaskTypeSuitability, assetRoleTypeWorkTaskTypeSuitabilityDto) -> {
            assetRoleTypeWorkTaskTypeSuitability.setRating(assetRoleTypeWorkTaskTypeSuitabilityDto.getRating());
            return assetRoleTypeWorkTaskTypeSuitability;
        };
    }

    @Override
    protected JpaRepository<AssetRoleTypeWorkTaskTypeSuitability, Long> getRepository() {
        return assetRoleWorkTaskSuitabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetRoleTypeWorkTaskTypeSuitability> getSpecificationExecutor() {
        return assetRoleWorkTaskSuitabilityRepository;
    }

    @Override
    protected Specification<AssetRoleTypeWorkTaskTypeSuitability> createSpecFromDto(AssetRoleTypeWorkTaskTypeSuitabilityDto assetRoleTypeWorkTaskTypeSuitabilityDto) {
        Long assetId = assetRoleTypeWorkTaskTypeSuitabilityDto.getAssetId();
        String assetName = assetRoleTypeWorkTaskTypeSuitabilityDto.getAssetName();
        Long assetRoleTypeId = assetRoleTypeWorkTaskTypeSuitabilityDto.getAssetRoleTypeId();
        String assetRoleTypeName = assetRoleTypeWorkTaskTypeSuitabilityDto.getAssetRoleTypeName();
        Long workTaskTypeId = assetRoleTypeWorkTaskTypeSuitabilityDto.getWorkTaskTypeId();
        String workTaskTypeName = assetRoleTypeWorkTaskTypeSuitabilityDto.getWorkTaskTypeName();
        Float rating = assetRoleTypeWorkTaskTypeSuitabilityDto.getRating();
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specAssId = SpecificationUtils.createSpecification(root -> root.get("asset").get("id"), assetId);
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specAssName = SpecificationUtils.createSpecification(root -> root.get("asset").get("name"), assetName);
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specRoleTypeId = SpecificationUtils.createSpecification(root -> root.get("assetRoleType").get("id"), assetRoleTypeId);
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specRoleTypeName = SpecificationUtils.createSpecification(root -> root.get("assetRoleType").get("name"), assetRoleTypeName);
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specTaskTypeId = SpecificationUtils.createSpecification(root -> root.get("workTaskType").get("id"), workTaskTypeId);
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specTaskTypeName = SpecificationUtils.createSpecification(root -> root.get("workTaskType").get("name"), workTaskTypeName);
        Specification<AssetRoleTypeWorkTaskTypeSuitability> specRating = SpecificationUtils.createSpecification(root -> root.get("rating"), rating);
        return specAssId.and(specAssName).and(specRoleTypeId).and(specRoleTypeName).and(specTaskTypeId).and(specTaskTypeName).and(specRating);
    }

    @Override
    protected JpaRepository<Asset, Long> getRowEntityUJpaRepository() {
        return assetRepository;
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getColumnEntityJpaRepository() {
        return workTaskTypeRepository;
    }

    @Override
    protected Predicate<AssetRoleTypeWorkTaskTypeSuitabilityDto> getSaveTransientEntityPredicate() {
        return assetRoleTypeWorkTaskTypeSuitabilityDto -> assetRoleTypeWorkTaskTypeSuitabilityDto.getRating() > 0;
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkTaskType.CAMEL_CASE;
    }

    @Override
    protected String getEntityAFieldName() {
        return Asset.CAMEL_CASE;
    }

    @Override
    protected JpaRepository<AssetRoleType, Long> getLayerRepository() {
        return assetRoleTypeRepository;
    }

    @Override
    protected BiFunction<WorkTaskType, Asset, AssetRoleTypeWorkTaskTypeSuitability> getIntersectionMapper(AssetRoleType layerContext) {
        return ((workTaskType, asset) -> new AssetRoleTypeWorkTaskTypeSuitability(asset, layerContext, workTaskType));
    }

    @Override
    protected String getEntityCFieldName() {
        return AssetRoleType.CAMEL_CASE;
    }
}
