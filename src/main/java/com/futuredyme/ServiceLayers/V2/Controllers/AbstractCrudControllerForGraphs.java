package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import org.slf4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;


public abstract class AbstractCrudControllerForGraphs<
        Entity extends SelfSerializing<Entity, Dto, Long> & ClosureNode<Entity, EntityClosure>,
        Dto extends DtoWrapper<Entity, Dto, Long>,
        EntityClosure extends Closure<Entity, EntityClosure>
        > {


    protected abstract GraphService<Entity, Dto, EntityClosure> getGraphService();
    protected abstract Logger getLogger();

    static protected <ExpectedResponse> ResponseEntity<ExpectedResponse> processWithDefaultExceptionHandling(Supplier<ResponseEntity<ExpectedResponse>> responseEntitySupplier, Logger logger) {
        return AbstractCrudController.processResponseWithErrorHandling(
                responseEntitySupplier,
                AbstractCrudController.getExceptionResponseEntityFunction(logger)
        );
    }
    @GetMapping("/graphs/byRootId/{id}")
    public ResponseEntity<?> getGraphByRootId(@PathVariable Long id, @RequestParam(required = false) Integer depth, @RequestParam(required = false) String depthOp) {
        if (depth == null)
            return AbstractCrudController.processResponseWithNotFoundSadPath(
                    () -> ResponseEntity.ok(getGraphService().getGraphByRootId(id)),
                    getLogger()
            );
        else {
            return processWithDefaultExceptionHandling(
                    () -> {
                        GraphDto<Dto> entitiesWithDepthCondition = getGraphService().getEntitiesWithDepthCondition(id, depth, depthOp);
                        return ResponseEntity.ok(entitiesWithDepthCondition);
                    },
                    getLogger()
            );
        }
    }


    // GET the entire graph
    @GetMapping("/graphs")
    public ResponseEntity<GraphDto<Dto>> getGraph() {
        return AbstractCrudController.processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(getGraphService().getGraph()),
                getLogger()
        );
    }

    /**
     * GET a graph using the request body to specify a subset of nodes.
     * */
    @PostMapping("/graphs/byNodeIdList")
    public ResponseEntity<GraphDto<Dto>> getGraphByNodeIdList(@RequestBody List<Long> idList) {
        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(getGraphService().getGraph(idList)),
                getLogger()
        );
    }

    /**
     * POST a graph using a nested JSON structure.
     * */
    @PostMapping("/graphs/byNestedDto")
    public ResponseEntity<GraphDto<Dto>> postByNestedDto(@RequestBody GenericNestedDto<Dto> nestedDto) {
        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(getGraphService().postNestedEntityTree(nestedDto)),
                getLogger()
        );
    }

    // PUT a graph
    @PutMapping("/graphs")
    public ResponseEntity<?> putEntityGraph(@RequestBody GraphDtoPutRequestBody<Dto> graphDtoPutRequestBody) {
        try {
            GraphDto<Dto> graphDto = getGraphService().putGraphDto(graphDtoPutRequestBody);
            return ResponseEntity.ok(graphDto);
        } catch (CircularHierarchyException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("originalGraph", graphDtoPutRequestBody.getGraphDto());

            // Returning the error response with a 400 Bad Request status
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/graphs/rootNodeList")
    public ResponseEntity<List<Dto>> getRootNodeList() {
        return processWithDefaultExceptionHandling(
                () -> ResponseEntity.ok(getGraphService().getDtoListOfRootNodes()),
                getLogger()
        );
    }


}
