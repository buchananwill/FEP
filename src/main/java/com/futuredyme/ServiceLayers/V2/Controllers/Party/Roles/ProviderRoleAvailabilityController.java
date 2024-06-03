package com.futuredyme.ServiceLayers.V2.Controllers.Party.Roles;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleAvailabilityDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ProviderRoleController.PROVIDER_ROLES_ENDPOINT + "/availabilities")
public class ProviderRoleAvailabilityController extends AbstractCrudControllerForBiIntersections<ProviderRoleAvailability, ProviderRoleAvailabilityDto, ProviderRole, Long, CycleSubspan, Long> {

    private final Logger logger = LoggerFactory.getLogger(ProviderRoleAvailabilityController.class);

    private final ProviderRoleAvailabilityService providerRoleAvailabilityService;

    public ProviderRoleAvailabilityController(ProviderRoleAvailabilityService providerRoleAvailabilityService) {
        this.providerRoleAvailabilityService = providerRoleAvailabilityService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BiIntersectionService<ProviderRoleAvailability, ProviderRoleAvailabilityDto, ProviderRole, Long, CycleSubspan, Long> getIntersectionService() {
        return providerRoleAvailabilityService;
    }
}
