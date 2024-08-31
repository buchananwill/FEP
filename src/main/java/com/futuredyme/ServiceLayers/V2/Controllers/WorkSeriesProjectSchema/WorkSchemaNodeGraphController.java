package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.GenericNestedNode;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.KnowledgeLevelSeriesGroup;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workSchemaNode")
public class WorkSchemaNodeGraphController extends AbstractCrudControllerForGraphs<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> {

    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;

    private static final Logger logger = LoggerFactory.getLogger(WorkSchemaNodeGraphController.class);
    private final WorkSchemaNodeTransformer workSchemaNodeTransformer;

    public WorkSchemaNodeGraphController(WorkSchemaNodeGraphService workSchemaNodeGraphService, WorkSchemaNodeTransformer workSchemaNodeTransformer) {
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.workSchemaNodeTransformer = workSchemaNodeTransformer;
    }

    @Override
    protected GraphService<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> getGraphService() {
        return workSchemaNodeGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping("/nestedWorkSchemaNodeGraph/{rootId}")
    public ResponseEntity<GenericNestedNode<?>> getNestedWorkSchemaNodeGraph(@PathVariable Long rootId) {
        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(workSchemaNodeGraphService.getNestedWorkSchemaNodeGraph(rootId)),
                getLogger()
        );
    }

    @PostMapping("/knowledgeLevelSeriesGroup")
    public ResponseEntity<Boolean> postKnowledgeLevelSeriesGroup(@RequestBody KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup) {
        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(workSchemaNodeTransformer.postKnowledgeLevelSeriesGroup(knowledgeLevelSeriesGroup)),
                getLogger()
        );
    }

    @GetMapping("/nestedWorkSchemaNodeGraph/byKnowledgeLevelSeries/{id}")
    public ResponseEntity<GenericNestedNode<KnowledgeLevelSeriesGroup>> getByKLSGroup(@PathVariable Long id, @RequestParam String workTaskTypeName) {
        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(workSchemaNodeGraphService.getKnowledgeLevelSeriesGroupAndWorkTaskTypeName(id, workTaskTypeName)),
                getLogger()
        );
    }
}
