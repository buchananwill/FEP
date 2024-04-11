package com.futuredyme.ServiceLayers.V2.Controllers.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.Entities.Physical.Asset.AssetTypeClosure;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/assets/types")
public class AssetTypeGraphController extends AbstractCrudControllerForGraphs<AssetType, AssetTypeDto, AssetTypeClosure> {

    private final Logger logger = LoggerFactory.getLogger(AssetTypeGraphController.class);

    private final AssetTypeGraphService assetTypeGraphService;

    public AssetTypeGraphController(AssetTypeGraphService assetTypeGraphService) {
        this.assetTypeGraphService = assetTypeGraphService;
    }

    @Override
    protected GraphService<AssetType, AssetTypeDto, AssetTypeClosure> getGraphService() {
        return assetTypeGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
