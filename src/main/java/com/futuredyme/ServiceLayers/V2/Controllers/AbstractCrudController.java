package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import jakarta.validation.Valid;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Supplier;


public abstract class AbstractCrudController<
        Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass
        > {

    public static final String DUPLICATE_KEY_VALUE = "duplicate key value";

    // GET a single entity by ID
    @GetMapping("/{id}")
    public ResponseEntity<Dto> getEntity(@PathVariable IdClass id) {
        return ResponseEntity.ok(getBaseService().getDtoById(id));

    }

    @GetMapping("/idList")
    public ResponseEntity<List<IdClass>> getIdList() {
        return ResponseEntity.ok(getBaseService().getEntityIdList());
    }

    protected abstract BaseService<Entity, Dto, IdClass> getBaseService();

    public static <ExpectedResponse> ResponseEntity<ExpectedResponse> processResponseWithErrorHandling(Supplier<ResponseEntity<ExpectedResponse>> happyPath, Function<Exception, ResponseEntity<ExpectedResponse>> sadPath) {
        try {
            return happyPath.get();
        } catch (Exception e) {
            return sadPath.apply(e);
        }
    }

    // GET all, no pagination.
    @GetMapping("/listAll")
    public ResponseEntity<List<Dto>> getAll() {
        return ResponseEntity.ok(getBaseService().getDtoList());

    }

    /**
     * Accepts request parameters.
     * */
    @GetMapping("/listById")
    public ResponseEntity<List<Dto>> getEntitiesFromIdList(@RequestParam List<IdClass> id) {
        return ResponseEntity.ok(getBaseService().getDtosFromIdList(id));
    }

    /**
     * Accepts a request body to also return existing entities.
     * */
    @PostMapping("/listById")
    public ResponseEntity<List<Dto>> getEntitiesFromIdListBody(@RequestBody List<IdClass> id) {
        return  ResponseEntity.ok(getBaseService().getDtosFromIdList(id));
    }

    /**
     * Accepts a request body of example DTOs.
     * */
    @PostMapping("/listByExampleList")
    public ResponseEntity<List<Dto>> getEntitiesFromExampleListBody(@RequestBody List<Dto> exampleList) {
        return ResponseEntity.ok(getBaseService().getDtosFromExampleList(exampleList));

    }

    protected Logger getLogger() {
        return LoggerFactory.getLogger(this.getClass());
    };

    // GET a page of entities
    @GetMapping()
    public ResponseEntity<Page<Dto>> getEntityPage(@PageableDefault Pageable pageable) {
        try {

            return ResponseEntity.ok(getBaseService().getDtoPage(pageable));

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST a new entity
    @PostMapping("/create")
    public ResponseEntity<Dto> createEntity(@Valid @RequestBody Dto entityDto) {
        Dto responseDto = getBaseService().createEntity(entityDto);
        return ResponseEntity.ok(responseDto);
    }

    // PUT update an existing entity
    @PutMapping("/{id}")
    public ResponseEntity<Dto> updateEntity(@PathVariable IdClass id, @RequestBody Dto dto) {
        Dto updatedOrganization = getBaseService().putEntity(id, dto);
        return ResponseEntity.ok(updatedOrganization);
    }

    // DELETE an entity
    @DeleteMapping("/{id}")
    public ResponseEntity<IdClass> deleteEntity(@PathVariable IdClass id) {
        getBaseService().deleteEntity(id);
        return ResponseEntity.noContent().build();
    }

}
