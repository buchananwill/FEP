package com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleTypeWorkTypeSuitabilityDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.ServiceLayers.Repositories.AssetRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleTypeRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTypeSuitability;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class AssetRoleSuitabilityService extends AbstractTriIntersectionService<
        AssetRoleTypeWorkTypeSuitability,
        AssetRoleTypeWorkTypeSuitabilityDto,
        Asset,
        Long,
        WorkType,
        Long,
        AssetRoleType,
        Long
        > {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }

    private final AssetRoleWorkTypeSuitabilityRepository assetRoleWorkTypeSuitabilityRepository;

    private final WorkTypeRepository workTypeRepository;

    private final AssetRoleTypeRepository assetRoleTypeRepository;

    private final AssetRepository assetRepository;

    public AssetRoleSuitabilityService(EntityManager entityManager, AssetRoleWorkTypeSuitabilityRepository assetRoleWorkTypeSuitabilityRepository, WorkTypeRepository workTypeRepository, AssetRoleTypeRepository assetRoleTypeRepository, AssetRepository assetRepository) {
        this.entityManager = entityManager;
        this.assetRoleWorkTypeSuitabilityRepository = assetRoleWorkTypeSuitabilityRepository;
        this.workTypeRepository = workTypeRepository;
        this.assetRoleTypeRepository = assetRoleTypeRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    protected PatchFromDto<AssetRoleTypeWorkTypeSuitability, AssetRoleTypeWorkTypeSuitabilityDto> getPatchingFunction() {
        return (assetRoleTypeWorkTypeSuitability, assetRoleTypeWorkTypeSuitabilityDto) -> {
            assetRoleTypeWorkTypeSuitability.setRating(assetRoleTypeWorkTypeSuitabilityDto.getRating());
            return assetRoleTypeWorkTypeSuitability;
        };
    }

    @Override
    protected JpaRepository<AssetRoleTypeWorkTypeSuitability, Long> getRepository() {
        return assetRoleWorkTypeSuitabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetRoleTypeWorkTypeSuitability> getSpecificationExecutor() {
        return assetRoleWorkTypeSuitabilityRepository;
    }

    @Override
    protected Specification<AssetRoleTypeWorkTypeSuitability> createSpecFromDto(AssetRoleTypeWorkTypeSuitabilityDto assetRoleTypeWorkTypeSuitabilityDto) {
        Long assetId = assetRoleTypeWorkTypeSuitabilityDto.getAssetId();
        String assetName = assetRoleTypeWorkTypeSuitabilityDto.getAssetName();
        Long assetRoleTypeId = assetRoleTypeWorkTypeSuitabilityDto.getAssetRoleTypeId();
        String assetRoleTypeName = assetRoleTypeWorkTypeSuitabilityDto.getAssetRoleTypeName();
        Long workTypeId = assetRoleTypeWorkTypeSuitabilityDto.getWorkTypeId();
        String workTypeCategoryName = assetRoleTypeWorkTypeSuitabilityDto.getWorkTypeCategory();
        Float rating = assetRoleTypeWorkTypeSuitabilityDto.getRating();
        Specification<AssetRoleTypeWorkTypeSuitability> specAssId = SpecificationUtils.createSpecification(root -> root.get("asset").get("id"), assetId);
        Specification<AssetRoleTypeWorkTypeSuitability> specAssName = SpecificationUtils.createSpecification(root -> root.get("asset").get("name"), assetName);
        Specification<AssetRoleTypeWorkTypeSuitability> specRoleTypeId = SpecificationUtils.createSpecification(root -> root.get("assetRoleType").get("id"), assetRoleTypeId);
        Specification<AssetRoleTypeWorkTypeSuitability> specRoleTypeName = SpecificationUtils.createSpecification(root -> root.get("assetRoleType").get("name"), assetRoleTypeName);
        Specification<AssetRoleTypeWorkTypeSuitability> specTaskTypeId = SpecificationUtils.createSpecification(root -> root.get("workType").get("id"), workTypeId);
        Specification<AssetRoleTypeWorkTypeSuitability> specWorkTypeCategory = SpecificationUtils.createSpecification(root -> root.get("workType").get("name"), workTypeCategoryName);
        Specification<AssetRoleTypeWorkTypeSuitability> specRating = SpecificationUtils.createSpecification(root -> root.get("rating"), rating);
        return specAssId.and(specAssName).and(specRoleTypeId).and(specRoleTypeName).and(specTaskTypeId).and(specWorkTypeCategory).and(specRating);
    }

    @Override
    protected JpaRepository<Asset, Long> getRowEntityUJpaRepository() {
        return assetRepository;
    }

    @Override
    protected JpaRepository<WorkType, Long> getColumnEntityJpaRepository() {
        return workTypeRepository;
    }

    @Override
    protected Predicate<AssetRoleTypeWorkTypeSuitabilityDto> getSaveTransientEntityPredicate() {
        return assetRoleTypeWorkTypeSuitabilityDto -> assetRoleTypeWorkTypeSuitabilityDto.getRating() > 0;
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkType.CAMEL_CASE;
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
    protected BiFunction<WorkType, Asset, AssetRoleTypeWorkTypeSuitability> getIntersectionMapper(AssetRoleType layerContext) {
        return ((workType, asset) -> new AssetRoleTypeWorkTypeSuitability(asset, layerContext, workType));
    }

    @Override
    protected String getEntityCFieldName() {
        return AssetRoleType.CAMEL_CASE;
    }
}
