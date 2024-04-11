package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class AssetTypeBatchService extends AbstractBatchService<AssetType, AssetTypeDto, Long> {

    private final AssetTypeService assetTypeService;

    public AssetTypeBatchService(AssetTypeService assetTypeService) {
        this.assetTypeService = assetTypeService;
    }

    @Override
    protected AbstractBaseService<AssetType, AssetTypeDto, Long> getAbstractBaseService() {
        return assetTypeService;
    }
}
