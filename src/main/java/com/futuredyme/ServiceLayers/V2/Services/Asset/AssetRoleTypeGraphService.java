package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeClosure;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class AssetRoleTypeGraphService extends AbstractGraphService<AssetRoleType, AssetRoleTypeDto, AssetRoleTypeClosure> {
    private final GenericClosureService<AssetRoleType, AssetRoleTypeClosure> assetRoleTypeClosureService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final AssetRoleTypeBatchService assetRoleTypeBatchService;
    private final AssetRoleTypeClosureRepository assetRoleTypeClosureRepository;

    public AssetRoleTypeGraphService(GenericClosureService<AssetRoleType, AssetRoleTypeClosure> assetRoleTypeClosureService, AssetRoleTypeService assetRoleTypeService, AssetRoleTypeBatchService assetRoleTypeBatchService,
                                     AssetRoleTypeClosureRepository assetRoleTypeClosureRepository) {
        this.assetRoleTypeClosureService = assetRoleTypeClosureService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetRoleTypeBatchService = assetRoleTypeBatchService;
        this.assetRoleTypeClosureRepository = assetRoleTypeClosureRepository;
    }

    @Override
    protected Class<AssetRoleType> getEntityClass() {
        return AssetRoleType.class;
    }

    @Override
    protected Class<AssetRoleTypeClosure> getEntityClosureClass() {
        return AssetRoleTypeClosure.class;
    }

    @Override
    protected GenericClosureService<AssetRoleType, AssetRoleTypeClosure> getGenericClosureService() {
        return assetRoleTypeClosureService;
    }

    @Override
    protected AbstractBaseService<AssetRoleType, AssetRoleTypeDto, Long> getBaseService() {
        return assetRoleTypeService;
    }

    @Override
    protected AbstractBatchService<AssetRoleType, AssetRoleTypeDto, Long> getBatchingService() {
        return assetRoleTypeBatchService;
    }

    @Override
    protected JpaRepository<AssetRoleTypeClosure, Long> getClosureRepository() {
        return assetRoleTypeClosureRepository;
    }
}
