package com.futuredyme.ServiceLayers.V3;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Closures.CircularHierarchyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v3/{entity}/graphs")
public class GenericCrudControllerForGraphs {


    private final GenericDtoGraphProcessor genericDtoGraphProcessor;

    public GenericCrudControllerForGraphs(GenericDtoGraphProcessor genericDtoGraphProcessor) {
        this.genericDtoGraphProcessor = genericDtoGraphProcessor;
    }

    @GetMapping("/byRootId/{id}")
    public ResponseEntity<?> getGraphByRootId(@PathVariable String entity, @PathVariable Long id, @RequestParam(required = false) Integer depth, @RequestParam(required = false) String depthOp) {

        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        if (depth == null) {

            return ResponseEntity.ok(genericDtoGraphProcessor.getGraphByRootId(graphProcessingContext, id));
        } else {
            return ResponseEntity.ok(genericDtoGraphProcessor.getEntitiesWithDepthCondition(graphProcessingContext, id, depth, depthOp));

        }
    }

    private static DtoGraphProcessingContext<?, ?> getContext(String entity) {
        return DtoDefinitionGraphs.getProcessingContextFromUrlVariable(entity);
    }

    // GET the entire graph
    @GetMapping("")
    public ResponseEntity<GraphDto<?>> getGraph(@PathVariable String entity) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        return ResponseEntity.ok(genericDtoGraphProcessor.getGraph(graphProcessingContext));
    }

    /**
     * GET a graph using the request body to specify a subset of nodes.
     */
    @PostMapping("/byNodeIdList")
    public ResponseEntity<GraphDto<?>> getGraphByNodeIdList(@PathVariable String entity, @RequestBody List<Long> idList) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        return ResponseEntity.ok(genericDtoGraphProcessor.getGraph(graphProcessingContext, idList));
    }

    /**
     * POST a graph using a nested JSON structure.
     */
    @PostMapping("/byNestedDto")
    public ResponseEntity<GraphDto<?>> postByNestedDto(@PathVariable String entity, @RequestBody String nestedDto) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        return ResponseEntity.ok(genericDtoGraphProcessor.postNestedEntityTree(graphProcessingContext, nestedDto));
    }

    /**
     * POST a graph using a list of nested JSON structures.
     */
    @PostMapping("/byNestedDtoList")
    public ResponseEntity<List<?>> postByNestedDtoList(@PathVariable String entity, @RequestBody String nestedDtoList) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        return ResponseEntity.ok(genericDtoGraphProcessor.postNestedEntityTreeList(graphProcessingContext, nestedDtoList));
    }

    /**
     * GET a graph as list of nested JSON structures.
     */
    @GetMapping("/byNestedDtoList")
    public ResponseEntity<List<?>> getByNestedDtoList(@PathVariable String entity) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        return ResponseEntity.ok(genericDtoGraphProcessor.getNestedEntityTreeList(graphProcessingContext));
    }

    // PUT a graph
    @PutMapping("")
    public ResponseEntity<?> putEntityGraph(@PathVariable String entity, @RequestBody String graphDtoPutRequestBody) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        try {
            return ResponseEntity.ok(
            genericDtoGraphProcessor.putGraphDto(graphProcessingContext, graphDtoPutRequestBody)
            );
        } catch (CircularHierarchyException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("originalGraph", graphDtoPutRequestBody);
            // Returning the error response with a 400 Bad Request status
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/rootNodeList")
    public ResponseEntity<List<?>> getRootNodeList(@PathVariable String entity) {
        DtoGraphProcessingContext<?, ?> graphProcessingContext = getContext(entity);
        return ResponseEntity.ok(genericDtoGraphProcessor.getDtoListOfRootNodes(graphProcessingContext));
    }


}
