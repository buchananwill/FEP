package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.ServiceLayers.Repositories.AssetTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class AssetTypeService extends AbstractTypeService<Asset, AssetType, AssetTypeDto > {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final AssetTypeRepository assetTypeRepository;

    public AssetTypeService(EntityManager entityManager, AssetTypeRepository assetTypeRepository) {
        this.entityManager = entityManager;
        this.assetTypeRepository = assetTypeRepository;
    }


    @Override
    protected Function<AssetTypeDto, AssetType> getEntityCreationFunction() {
        return assetTypeDto -> new AssetType(assetTypeDto.getName(), assetTypeDto.getIsMoveable());
    }

    @Override
    protected JpaRepository<AssetType, Long> getRepository() {
        return assetTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetType> getSpecificationExecutor() {
        return assetTypeRepository;
    }

    @Override
    protected Specification<AssetType> createSpecFromDto(AssetTypeDto assetTypeDto) {
        String name = assetTypeDto.getName();
        boolean isMoveable = assetTypeDto.getIsMoveable();
        Specification<AssetType> specName = SpecificationUtils.createSpecification(root -> root.get("name"), name);
        Specification<AssetType> specMoveable = SpecificationUtils.createSpecification(root -> root.get("isMoveable"), isMoveable);
        return specName.and(specMoveable);
    }
}
