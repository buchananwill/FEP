package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


public abstract class AbstractCrudControllerForGraphs<
        Entity extends SelfSerializing<Entity, Dto, Long> & ClosureNode<Entity, EntityClosure>,
        Dto extends DtoWrapper<Entity, Dto, Long>,
        EntityClosure extends Closure<Entity, EntityClosure>
        > {

    protected abstract GraphService<Entity, Dto, EntityClosure> getGraphService();



    // GET the entire graph
    @GetMapping("/graphs")
    public ResponseEntity<?> getGraph() {
        return AbstractCrudController.processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(getGraphService().getGraph())
        );
    }

    @GetMapping("/graphs/byRootId/{id}")
    public ResponseEntity<?> getGraphByRootName(@PathVariable Long id) {
        return AbstractCrudController.processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(getGraphService().getGraphByRootId(id))
        );
    }


    // PUT a graph
    @PutMapping("/graphs")
    public ResponseEntity<Object> putEntityGraph(@RequestBody GraphDtoPutRequestBody<Dto> graphDtoPutRequestBody) {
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



}
