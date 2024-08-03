package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.EntityViews.WorkTaskTypeToPartyClassificationDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForTriIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.TriIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workTaskType/providerRoleTypeSuitabilities")
public class ProviderRoleTypeSuitabilityController extends AbstractCrudControllerForTriIntersections<
        ProviderRoleTypeWorkTaskTypeSuitability,
        ProviderRoleTypeWorkTaskTypeSuitabilityDto,
        Party,
        Long,
        WorkTaskType,
        Long,
        ProviderRoleType,
        Long> {

    private final Logger logger = LoggerFactory.getLogger(ProviderRoleTypeSuitabilityController.class);

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;

    public ProviderRoleTypeSuitabilityController(ProviderRoleSuitabilityService providerRoleSuitabilityService) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TriIntersectionService<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto, Party, Long, WorkTaskType, Long, ProviderRoleType, Long> getIntersectionService() {
        return providerRoleSuitabilityService;
    }

    @GetMapping("/wttClasses")
    public ResponseEntity<List<WorkTaskTypeToPartyClassificationDto>> getWttClasses() {
        return processResponseWithDefaultErrorHandling(
                ()-> ResponseEntity.ok(providerRoleSuitabilityService.getWttToPartyClassifications()),
                getLogger()
        );
    }
}
