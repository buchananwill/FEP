package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeDto;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class AssetRoleService extends AbstractBaseWithTypeService<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> {

    private final AssetRoleRepository assetRoleRepository;

    private final AssetRoleTypeService assetRoleTypeService;

    private final AssetService assetService;

    public AssetRoleService(AssetRoleRepository assetRoleRepository, AssetRoleTypeService assetRoleTypeService, AssetService assetService) {
        this.assetRoleRepository = assetRoleRepository;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetService = assetService;
    }

    @Override
    protected JpaRepository<AssetRole, Long> getRepository() {
        return assetRoleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetRole> getSpecificationExecutor() {
        return assetRoleRepository;
    }

    @Override
    protected TypeService<AssetRole, AssetRoleType, AssetRoleTypeDto> getTypeService() {
        return assetRoleTypeService;
    }

    @Override
    protected BiFunction<AssetRoleType, AssetRoleDto, AssetRole> getCreateEntityWithTypeAndDtoFunction() {
        return ((assetRoleType, assetRoleDto) -> {
            Asset asset = assetService.getEntityById(assetRoleDto.getAssetId());
            return new AssetRole(asset, assetRoleDto.getName(), assetRoleType);
        });
    }

    @Override
    protected Function<AssetRoleDto, AssetRoleTypeDto> getTypeDtoFromDtoExtractor() {
        return AssetRoleDto::getAssetRoleType;
    }

    @Override
    protected PatchFromDto<AssetRole, AssetRoleDto> getPatchWithoutType() {
        return (assetRole, assetRoleDto) -> {
            assetRole.setName(assetRoleDto.getName());
            return assetRole;
        };

    }
}
