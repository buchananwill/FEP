package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.Entities.Physical.Asset.AssetTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class AssetTypeService extends AbstractTypeService<Asset, AssetType, AssetTypeDto > {

    private final AssetTypeRepository assetTypeRepository;

    public AssetTypeService(AssetTypeRepository assetTypeRepository) {
        this.assetTypeRepository = assetTypeRepository;
    }

    @Override
    public AssetType getOrCreateType(AssetTypeDto dto) {
        return assetTypeRepository.findById(dto.getId()).orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));
    }

    @Override
    protected Function<AssetTypeDto, AssetType> getEntityCreateAndSaveFunction() {
        return (assetTypeDto) -> assetTypeRepository.save(getEntityCreationFunction().apply(assetTypeDto));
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
}
