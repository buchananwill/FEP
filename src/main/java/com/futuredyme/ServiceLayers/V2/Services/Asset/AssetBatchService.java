package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Service
public class AssetBatchService extends AbstractBatchWithTypeService<Asset, AssetDto, Long, AssetType, AssetTypeDto> {

    private final AssetTypeBatchService assetTypeBatchService;

    private final AssetService assetService;

    public AssetBatchService(AssetTypeBatchService assetTypeBatchService, AssetService assetService) {
        this.assetTypeBatchService = assetTypeBatchService;
        this.assetService = assetService;
    }

    @Override
    protected AbstractBaseWithTypeService<Asset, AssetDto, Long, AssetType, AssetTypeDto> getBaseWithTypeService() {
        return assetService;
    }

    @Override
    protected AbstractBatchService<AssetType, AssetTypeDto, Long> getBatchServiceForType() {
        return assetTypeBatchService;
    }

    @Override
    protected Function<AssetDto, AssetTypeDto> getTypeDtoAccessor() {
        return assetService.getTypeDtoFromDtoExtractor();
    }

    @Override
    protected BiConsumer<Asset, AssetType> getEntityTypeSetter() {
        return Asset::setType;
    }
}
