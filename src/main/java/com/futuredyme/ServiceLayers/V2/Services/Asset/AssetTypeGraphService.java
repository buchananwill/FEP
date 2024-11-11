package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Asset.AssetTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.AssetTypeClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class AssetTypeGraphService extends AbstractGraphService<AssetType, AssetTypeDto, AssetTypeClosure> {

    private final AssetTypeService assetTypeService;

    private final AssetTypeBatchService assetTypeBatchService;

    private final AssetTypeClosureRepository assetTypeClosureRepository;

    private final GenericClosureService<AssetType, AssetTypeClosure> assetTypeGenericClosureService;

    public AssetTypeGraphService(AssetTypeService assetTypeService, AssetTypeBatchService assetTypeBatchService, AssetTypeClosureRepository assetTypeClosureRepository, GenericClosureService<AssetType, AssetTypeClosure> assetTypeGenericClosureService) {
        this.assetTypeService = assetTypeService;
        this.assetTypeBatchService = assetTypeBatchService;
        this.assetTypeClosureRepository = assetTypeClosureRepository;
        this.assetTypeGenericClosureService = assetTypeGenericClosureService;
    }

    @Override
    protected GenericClosureService<AssetType, AssetTypeClosure> getGenericClosureService() {
        return assetTypeGenericClosureService;
    }

    @Override
    protected Class<AssetType> getEntityClass() {
        return null;
    }

    @Override
    protected Class<AssetTypeClosure> getEntityClosureClass() {
        return null;
    }

    @Override
    protected AbstractBaseService<AssetType, AssetTypeDto, Long> getBaseService() {
        return assetTypeService;
    }

    @Override
    protected AbstractBatchService<AssetType, AssetTypeDto, Long> getBatchingService() {
        return assetTypeBatchService;
    }

    @Override
    protected JpaRepository<AssetTypeClosure, Long> getClosureRepository() {
        return assetTypeClosureRepository;
    }
}
