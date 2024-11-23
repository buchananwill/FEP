package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationList;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.GenericNestedNode;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.KnowledgeLevelSeriesGroup;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeTransformer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workSchemaNodes")
public class WorkSchemaNodeGraphController  {

    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;

    private final WorkSchemaNodeTransformer workSchemaNodeTransformer;

    public WorkSchemaNodeGraphController(WorkSchemaNodeGraphService workSchemaNodeGraphService, WorkSchemaNodeTransformer workSchemaNodeTransformer) {
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.workSchemaNodeTransformer = workSchemaNodeTransformer;
    }


    @GetMapping("/sunburstChart/byRootId/{rootId}")
    public ResponseEntity<GenericNestedNode<?>> getNestedWorkSchemaNodeGraph(@PathVariable Long rootId) {
        return ResponseEntity.ok(workSchemaNodeGraphService.getNestedWorkSchemaNodeGraph(rootId));
    }

    @PostMapping("/knowledgeLevelSeriesGroup")
    public ResponseEntity<Boolean> postKnowledgeLevelSeriesGroup(@RequestBody KnowledgeLevelSeriesGroup<DeliveryAllocationList> knowledgeLevelSeriesGroup) {
        return ResponseEntity.ok(workSchemaNodeTransformer.postKnowledgeLevelSeriesGroup(knowledgeLevelSeriesGroup));
    }

    @GetMapping("/sunburstChart/byKnowledgeLevelSeries/{id}")
    public ResponseEntity<GenericNestedNode<KnowledgeLevelSeriesGroup<DeliveryAllocationList>>> getByKLSGroup(@PathVariable Long id, @RequestParam String workTaskTypeName) {
        return ResponseEntity.ok(workSchemaNodeGraphService.getKnowledgeLevelSeriesGroupAndWorkTaskTypeName(id, workTaskTypeName));
    }
}
