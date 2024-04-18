package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Service
public class AssetRoleBatchService extends AbstractBatchWithTypeService<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> {

    private final AssetRoleService assetRoleService;

    private final AssetRoleTypeBatchService assetRoleTypeBatchService;

    public AssetRoleBatchService(AssetRoleService assetRoleService, AssetRoleTypeBatchService assetRoleTypeBatchService) {
        this.assetRoleService = assetRoleService;
        this.assetRoleTypeBatchService = assetRoleTypeBatchService;
    }

    @Override
    protected AbstractBaseWithTypeService<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> getBaseWithTypeService() {
        return assetRoleService;
    }

    @Override
    protected AbstractBatchService<AssetRoleType, AssetRoleTypeDto, Long> getBatchServiceForType() {
        return assetRoleTypeBatchService;
    }

    @Override
    protected Function<AssetRoleDto, AssetRoleTypeDto> getTypeDtoAccessor() {
        return assetRoleService.getTypeDtoFromDtoExtractor();
    }

    @Override
    protected BiConsumer<AssetRole, AssetRoleType> getEntityTypeSetter() {
        return AssetRole::setType;
    }
}
