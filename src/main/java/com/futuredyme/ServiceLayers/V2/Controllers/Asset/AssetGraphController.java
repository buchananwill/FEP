package com.futuredyme.ServiceLayers.V2.Controllers.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetClosure;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/assets")
public class AssetGraphController extends AbstractCrudControllerForGraphs<Asset, AssetDto, AssetClosure> {

    private final Logger logger = LoggerFactory.getLogger(AssetGraphController.class);

    private final AssetGraphService assetGraphService;

    public AssetGraphController(AssetGraphService assetGraphService) {
        this.assetGraphService = assetGraphService;
    }

    @Override
    protected GraphService<Asset, AssetDto, AssetClosure> getGraphService() {
        return assetGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
