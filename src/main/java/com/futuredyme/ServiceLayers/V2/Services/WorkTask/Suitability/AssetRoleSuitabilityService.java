package com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Secondary.AssetRoleWorkTaskSuitabilityDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Asset.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class AssetRoleSuitabilityService extends AbstractTriIntersectionService<
        AssetRoleTypeWorkTaskTypeSuitability,
        AssetRoleWorkTaskSuitabilityDto,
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
    protected PatchFromDto<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto> getPuttingFunction() {
        return (assetRoleTypeWorkTaskTypeSuitability, assetRoleWorkTaskSuitabilityDto) -> {
            assetRoleTypeWorkTaskTypeSuitability.setRating(assetRoleWorkTaskSuitabilityDto.getRating());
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
    protected JpaRepository<Asset, Long> getRowEntityUJpaRepository() {
        return assetRepository;
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getColumnEntityJpaRepository() {
        return workTaskTypeRepository;
    }

    @Override
    protected Predicate<AssetRoleWorkTaskSuitabilityDto> getSaveTransientEntityPredicate() {
        return assetRoleWorkTaskSuitabilityDto -> assetRoleWorkTaskSuitabilityDto.getRating() > 0;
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
