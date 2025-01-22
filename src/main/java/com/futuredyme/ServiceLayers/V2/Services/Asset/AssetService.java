package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.ServiceLayers.Repositories.AssetRepository;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class AssetService extends AbstractBaseWithTypeService<Asset, AssetDto, AssetType, AssetTypeDto> {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final AssetTypeService assetTypeService;

    private final AssetRepository assetRepository;

    private final PartyRepository partyRepository;

    public AssetService(EntityManager entityManager, AssetTypeService assetTypeService, AssetRepository assetRepository, PartyRepository partyRepository) {
        this.entityManager = entityManager;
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
        return AssetDto::type;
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
