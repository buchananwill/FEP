package com.futuredyme.ServiceLayers.V2.Controllers.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchWithTypeController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/assets")
public class AssetController extends AbstractCrudBatchWithTypeController<Asset, AssetDto, Long, AssetType, AssetTypeDto> {

//    private final Logger logger = LoggerFactory.getLogger(AssetController.class);

    private final AssetBatchService assetBatchService;

    private final AssetService assetService;

    private final AssetTypeService assetTypeService;

    private final AssetTypeBatchService assetTypeBatchService;

    public AssetController(AssetBatchService assetBatchService, AssetService assetService, AssetTypeService assetTypeService, AssetTypeBatchService assetTypeBatchService) {
        this.assetBatchService = assetBatchService;
        this.assetService = assetService;
        this.assetTypeService = assetTypeService;
        this.assetTypeBatchService = assetTypeBatchService;
    }

    @Override
    protected BatchWithTypeService<Asset, AssetDto, Long, AssetType, AssetTypeDto> getBatchingService() {
        return assetBatchService;
    }

    @Override
    protected BaseBatchService<AssetType, AssetTypeDto, Long> getTypeBatchingService() {
        return assetTypeBatchService;
    }

//    @Override
//    protected Logger getLogger() {
//        return logger;
//    }

    @Override
    protected TypeService<Asset, AssetType, AssetTypeDto> getTypeService() {
        return assetTypeService;
    }

    @Override
    protected BaseWithTypeService<Asset, AssetDto, Long, AssetType, AssetTypeDto> getBaseWithTypeService() {
        return assetService;
    }


}
