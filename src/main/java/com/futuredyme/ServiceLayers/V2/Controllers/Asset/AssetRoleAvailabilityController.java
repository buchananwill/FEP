package com.futuredyme.ServiceLayers.V2.Controllers.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailability;
import com.futuredyme.Dto.Generic.Tertiary.AssetRoleAvailabilityDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleAvailabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AssetRoleController.ASSET_ROLE_CONTROLLER_ENDPOINT + "/availabilities")
public class AssetRoleAvailabilityController extends AbstractCrudControllerForBiIntersections<AssetRoleAvailability, AssetRoleAvailabilityDto, AssetRole, Long, CycleSubspan, Long> {

    private final Logger logger = LoggerFactory.getLogger(AssetRoleAvailabilityController.class);

    private final AssetRoleAvailabilityService assetRoleAvailabilityService;

    public AssetRoleAvailabilityController(AssetRoleAvailabilityService assetRoleAvailabilityService) {
        this.assetRoleAvailabilityService = assetRoleAvailabilityService;
    }


    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BiIntersectionService<AssetRoleAvailability, AssetRoleAvailabilityDto, AssetRole, Long, CycleSubspan, Long> getIntersectionService() {
        return assetRoleAvailabilityService;
    }
}
