package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryMapRecord;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/resourceFlow")
@Slf4j
public class ResourceFlowQueryController {

    private final ResourceFlowGraphService resourceFlowGraphService;

    public ResourceFlowQueryController(ResourceFlowGraphService resourceFlowGraphService) {
        this.resourceFlowGraphService = resourceFlowGraphService;
    }

    @PostMapping
    public ResponseEntity<?> getResourceFlowOutcome(@RequestBody ResourceFlowQueryMapRecord query) {


        return ResponseEntity.ok(resourceFlowGraphService.buildGraph(query));
    }

    @GetMapping
    public ResponseEntity<ResourceFlowResponse> getFlowTestFullPlan() {
        return ResponseEntity.ok(resourceFlowGraphService.flowTestFullPlan());
    }

}
