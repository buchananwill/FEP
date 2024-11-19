package com.futuredyme.ServiceLayers.V3;

import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/v3/{entity}")
public class GenericCrudController {

    public static final String DUPLICATE_KEY_VALUE = "duplicate key value";
    private final GenericDtoProcessor genericDtoProcessor;

    public GenericCrudController(GenericDtoProcessor genericDtoProcessor) {
        this.genericDtoProcessor = genericDtoProcessor;
    }


    // GET a single entity by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getDto(@PathVariable String entity, @PathVariable Long id) {
        DtoProcessingContext<?, ?, ?> dtoDefinition = getContext(entity);

        return ResponseEntity.ok(genericDtoProcessor.read(dtoDefinition, id));

    }

    private static DtoProcessingContext<?, ?, ?> getContext(String entity) {
        return DtoDefinition.getProcessingContextFromUrlVariable(entity);
    }

    @GetMapping("/idList")
    public  ResponseEntity<List<Long>> getIdList(@PathVariable String entity) {
        DtoProcessingContext<?, ?, ?> context = getContext(entity);

        return ResponseEntity.ok(genericDtoProcessor.getIdList(context));
    }

    // GET all, no pagination.
    @GetMapping("/listAll")
    public ResponseEntity<List<?>> getAll(@PathVariable String entity) {
        return ResponseEntity.ok(genericDtoProcessor.getDtoList(getContext(entity)));

    }

    /**
     * Accepts request parameters.
     * */
    @GetMapping("/listById")
    public ResponseEntity<List<?>> getEntitiesFromIdList(@PathVariable String entity, @RequestParam List<Long> id) {
        return ResponseEntity.ok(genericDtoProcessor.getDtosFromIdList(getContext(entity), id));
    }

    /**
     * Accepts a request body to also return existing entities.
     * */
    @PostMapping("/listById")
    public ResponseEntity<List<?>> getEntitiesFromIdListBody(@PathVariable String entity, @RequestBody List<Long> id) {
        return  ResponseEntity.ok(genericDtoProcessor.getDtosFromIdList( getContext(entity), id));
    }

    /**
     * Accepts a request body of example DTOs.
     * */
    @PostMapping("/listByExampleList")
    public ResponseEntity<List<?>> getDtoListFromExampleListBody(@PathVariable String entity, @RequestBody String exampleList) {
        return ResponseEntity.ok(genericDtoProcessor.getDtosFromExampleList(getContext(entity), exampleList));
    }

    protected Logger getLogger() {
        return LoggerFactory.getLogger(this.getClass());
    };

    // GET a page of entities
    @GetMapping()
    public ResponseEntity<Page<?>> getDtoPage(@PathVariable String entity, @PageableDefault Pageable pageable, PagedResourcesAssembler<?> assembler) {
        try {
            return ResponseEntity.ok(genericDtoProcessor.getDtoPage(getContext(entity), pageable));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST a new entity
    @PostMapping("/create")
    public ResponseEntity<?> createEntity(@PathVariable String entity, @RequestBody String entityDto) {
        DtoProcessingContext<?, ?, ?> dtoDefinition = getContext(entity);
        return ResponseEntity.ok(genericDtoProcessor.create(dtoDefinition, entityDto));

    }

    // PUT update an existing entity
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEntity(@PathVariable String entity, @PathVariable Long id, @RequestBody String dto) {
        return ResponseEntity.ok(genericDtoProcessor.updateEntity(getContext(entity), id, dto));
    }

    // DELETE an entity
    @DeleteMapping("/{id}")
    public ResponseEntity<Long> deleteEntity(@PathVariable String entity, @PathVariable Long id) {
        genericDtoProcessor.deleteEntity(getContext(entity), id);
        return ResponseEntity.ok(id);
    }
    @PostMapping
    public ResponseEntity<List<?>> createEntitiesFromDtoList(@PathVariable String entity, @RequestBody String dtoList) {
        return ResponseEntity.ok(genericDtoProcessor.createEntities(getContext(entity), dtoList));
    }



    @PutMapping
    public ResponseEntity<List<?>> putEntitiesFromDtoList(@PathVariable String entity, @RequestBody String dtoList) {
        return ResponseEntity.ok(genericDtoProcessor.updateEntities(getContext(entity), dtoList));

    }
    @DeleteMapping
    public ResponseEntity<List<Long>> deleteEntitiesFromDtoList(@PathVariable String entity, @RequestBody List<Long> idList) {
        genericDtoProcessor.deleteEntitiesFromIdList(getContext(entity), idList);
        return ResponseEntity.ok(idList);
    }

}
