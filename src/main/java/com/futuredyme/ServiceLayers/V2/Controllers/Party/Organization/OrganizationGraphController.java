package com.futuredyme.ServiceLayers.V2.Controllers.Party.Organization;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/organizations")
public class OrganizationGraphController extends AbstractCrudControllerForGraphs<Organization, OrganizationDto, OrganizationRelationship> {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationGraphController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    private final OrganizationGraphService organizationGraphService;

    public OrganizationGraphController(OrganizationGraphService organizationGraphService) {
        this.organizationGraphService = organizationGraphService;

    }

    @Override
    protected GraphService<Organization, OrganizationDto, OrganizationRelationship> getGraphService() {
        return organizationGraphService;
    }

    @GetMapping("/graphs/byOrganizationType/{organizationType}")
    public ResponseEntity<GraphDto<OrganizationDto>> getAssignmentsByOrganizationType(@PathVariable Long organizationType) {


        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(organizationGraphService.getGraphByOrgTypeId(organizationType)),
                getLogger()
        );
    }
}
