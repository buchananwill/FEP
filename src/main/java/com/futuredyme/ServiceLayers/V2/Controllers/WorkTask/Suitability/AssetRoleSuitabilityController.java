package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForTriIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.TriIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workTaskTypes/assetRoleSuitabilities")
public class AssetRoleSuitabilityController extends AbstractCrudControllerForTriIntersections<
        AssetRoleTypeWorkTaskTypeSuitability,
        AssetRoleTypeWorkTaskTypeSuitabilityDto,
        Asset,
        Long,
        WorkTaskType,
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
    protected TriIntersectionService<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleTypeWorkTaskTypeSuitabilityDto, Asset, Long, WorkTaskType, Long, AssetRoleType, Long> getIntersectionService() {
        return assetRoleSuitabilityService;
    }
}
