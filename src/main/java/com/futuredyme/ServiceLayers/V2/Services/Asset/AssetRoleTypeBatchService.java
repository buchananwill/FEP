package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class AssetRoleTypeBatchService extends AbstractBatchService<AssetRoleType, AssetRoleTypeDto, Long> {

    private final AssetRoleTypeService assetRoleTypeService;

    public AssetRoleTypeBatchService(AssetRoleTypeService assetRoleTypeService) {
        this.assetRoleTypeService = assetRoleTypeService;
    }

    @Override
    protected AbstractBaseService<AssetRoleType, AssetRoleTypeDto, Long> getAbstractBaseService() {
        return assetRoleTypeService;
    }
}
