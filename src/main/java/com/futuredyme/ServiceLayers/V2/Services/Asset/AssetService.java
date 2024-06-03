package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetRepository;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.GeneratorsV2.AssetRoleGenerator;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssetService extends AbstractBaseWithTypeService<Asset, AssetDto, Long, AssetType, AssetTypeDto> {

    private final AssetTypeService assetTypeService;

    private final AssetRepository assetRepository;

    private final PartyRepository partyRepository;

    public AssetService(AssetTypeService assetTypeService, AssetRepository assetRepository, PartyRepository partyRepository, AssetRoleGenerator assetRoleGenerator) {
        this.assetTypeService = assetTypeService;
        this.assetRepository = assetRepository;
        this.partyRepository = partyRepository;
    }

    @Override
    protected JpaRepository<Asset, Long> getRepository() {
        return assetRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Asset> getSpecificationExecutor() {
        return assetRepository;
    }



    @Override
    protected TypeService<Asset, AssetType, AssetTypeDto> getTypeService() {
        return assetTypeService;
    }

    @Override
    protected BiFunction<AssetType, AssetDto, Asset> getCreateEntityWithTypeAndDtoFunction() {
        return (assetType, assetDto) -> {
            Long l = assetDto.ownerId();
            if (l != null) {
                Party party = partyRepository.findById(l).orElseThrow();
                return new Asset(assetDto.name(), assetType, party);
            } else {
                return new Asset(assetDto.name(), assetType);
            }
        };
    }

    @Override
    protected Function<AssetDto, AssetTypeDto> getTypeDtoFromDtoExtractor() {
        return assetDto -> new AssetTypeDto(assetDto.assetTypeId(), assetDto.assetTypeName(), assetDto.assetTypeIsMoveable());
    }

    @Override
    protected PatchFromDto<Asset, AssetDto> getPatchWithoutType() {
        return (asset, assetDto) -> {
            asset.setName(assetDto.name());
            Long ownerId = asset.getOwner().getId();
            Long ownerIdFromDto = assetDto.ownerId();
            if (!ownerId.equals(ownerIdFromDto)) {
                Party party = partyRepository.findById(ownerIdFromDto).orElseThrow();
                asset.setOwner(party);
            }
            return asset;
        };
    }



}
