package com.futuredyme.ServiceLayers.V2.Controllers.Schedules;

import com.futuredyme.Dto.DataSummaries.OrganizationLeafCycleSubspanGroupFeasibilityDto;
import com.futuredyme.Dto.DataSummaries.OrganizationLeafTotalAllocationFeasibilityDto;
import com.futuredyme.Dto.DataSummaries.TaskAreaPerKnowledgeDomainDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.KnowledgeDomainFeasibilityService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.OrganizationFeasibilityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/schedule/feasibilityReport")
public class FeasibilityController {

    private final Logger logger = LoggerFactory.getLogger(FeasibilityController.class);

    private final OrganizationFeasibilityService organizationFeasibilityService;
    private final KnowledgeDomainFeasibilityService knowledgeDomainFeasibilityService;

    public FeasibilityController(OrganizationFeasibilityService organizationFeasibilityService, KnowledgeDomainFeasibilityService knowledgeDomainFeasibilityService) {
        this.organizationFeasibilityService = organizationFeasibilityService;
        this.knowledgeDomainFeasibilityService = knowledgeDomainFeasibilityService;
    }


    @GetMapping("/organizationLeafTotals/{cycleId}")
    public ResponseEntity<List<OrganizationLeafTotalAllocationFeasibilityDto>> getOrganizationLeafTotals(@PathVariable Long cycleId) {
        return ResponseEntity.ok(organizationFeasibilityService.getTotalAllocations(cycleId));
    }

    @GetMapping("/organizationLeafCycleSubspanGroups/{cycleId}/{organizationId}")
    public ResponseEntity<List<OrganizationLeafCycleSubspanGroupFeasibilityDto>> getOrganizationCycleSubspanGroups(@PathVariable Long cycleId, @PathVariable Long organizationId) {
        return ResponseEntity.ok(organizationFeasibilityService.getCycleSubspanGroupAllocations(cycleId, organizationId));
    }

    @GetMapping("/taskAreaPerKnowledgeDomain")
    public ResponseEntity<List<TaskAreaPerKnowledgeDomainDto>> getTaskAreasPerKnowledgeDomain() {
        return ResponseEntity.ok(knowledgeDomainFeasibilityService.getTaskAreasPerKnowledgeDomain());
    }

    @GetMapping("/knowledgeDomains/{knowledgeDomainId}")
    public ResponseEntity<ResourceFlowResponse> getResourceFlowByKnowledgeDomain(@PathVariable Long knowledgeDomainId) {
        return ResponseEntity.ok(knowledgeDomainFeasibilityService.getResourceFlowAnalysis(knowledgeDomainId));
    }

}
