package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/resourceFlow")
@Slf4j
public class ResourceFlowQueryController {

    private final ResourceFlowGraphBuilder resourceFlowGraphBuilder;

    public ResourceFlowQueryController(ResourceFlowGraphBuilder resourceFlowGraphBuilder) {
        this.resourceFlowGraphBuilder = resourceFlowGraphBuilder;
    }

    @PostMapping
    public ResponseEntity<?> getResourceFlowOutcome(@RequestBody ResourceFlowQuery query) {


        return ResponseEntity.ok(resourceFlowGraphBuilder.buildGraph(query));
    }

}
