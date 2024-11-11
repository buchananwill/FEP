package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetClosure;
import com.futuredyme.ServiceLayers.Repositories.AssetClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class AssetGraphService extends AbstractGraphService<Asset, AssetDto, AssetClosure> {

    private final AssetService assetService;

    private final AssetBatchService assetBatchService;

    private final AssetClosureRepository assetClosureRepository;

    private final GenericClosureService<Asset, AssetClosure> assetGenericClosureService;

    public AssetGraphService(AssetService assetService, AssetBatchService assetBatchService, AssetClosureRepository assetClosureRepository, GenericClosureService<Asset, AssetClosure> assetGenericClosureService) {
        this.assetService = assetService;
        this.assetBatchService = assetBatchService;
        this.assetClosureRepository = assetClosureRepository;
        this.assetGenericClosureService = assetGenericClosureService;
    }

    @Override
    protected GenericClosureService<Asset, AssetClosure> getGenericClosureService() {
        return assetGenericClosureService;
    }

    @Override
    protected Class<Asset> getEntityClass() {
        return Asset.class;
    }

    @Override
    protected Class<AssetClosure> getEntityClosureClass() {
        return AssetClosure.class;
    }

    @Override
    protected AbstractBaseService<Asset, AssetDto, Long> getBaseService() {
        return assetService;
    }

    @Override
    protected AbstractBatchService<Asset, AssetDto, Long> getBatchingService() {
        return assetBatchService;
    }

    @Override
    protected JpaRepository<AssetClosure, Long> getClosureRepository() {
        return assetClosureRepository;
    }
}
