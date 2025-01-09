package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleTypeWorkTypeSuitabilityDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForTriIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.TriIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workTypes/assetRoleSuitabilities")
public class AssetRoleSuitabilityController extends AbstractCrudControllerForTriIntersections<
        AssetRoleTypeWorkTypeSuitability,
        AssetRoleTypeWorkTypeSuitabilityDto,
        Asset,
        Long,
        WorkType,
        Long,
        AssetRoleType,
        Long
        > {

    private final Logger logger = LoggerFactory.getLogger(AssetRoleSuitabilityController.class);

    private final AssetRoleSuitabilityService assetRoleSuitabilityService;

    public AssetRoleSuitabilityController(AssetRoleSuitabilityService assetRoleSuitabilityService) {
        this.assetRoleSuitabilityService = assetRoleSuitabilityService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TriIntersectionService<AssetRoleTypeWorkTypeSuitability, AssetRoleTypeWorkTypeSuitabilityDto, Asset, Long, WorkType, Long, AssetRoleType, Long> getIntersectionService() {
        return assetRoleSuitabilityService;
    }
}
