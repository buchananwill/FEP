package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public abstract class AbstractCrudControllerForItems<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & CollectionEntity<Entity, IdClass, ItemEntity, ReferencedEntity>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        ItemEntity extends ItemEntityRead<Entity, IdClass, ItemEntity, ReferencedEntity>,
        ReferencedEntity
        > {

    public static final String COLLECTION_ID = "collectionId";

    protected abstract CollectionService<Entity, Dto, IdClass, ItemEntity, ReferencedEntity> getService();


    // GET a single entity by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getEntity(@PathVariable IdClass id, @PathVariable IdClass collectionId) {
        try {
            return ResponseEntity.ok(getService().getDtoById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET a list of entities
    @GetMapping()
    public ResponseEntity<?> getEntityList() {
        try {
            return ResponseEntity.ok(getService().getDtoList());
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST a new entity
    @PostMapping
    public ResponseEntity<?> createEntity(@RequestBody Dto entityDto) {
        Dto wrapperResponseEntity = getService().createEntity(entityDto);
        return ResponseEntity.ok(wrapperResponseEntity);
    }

    // PUT update an existing entity
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEntity(@PathVariable IdClass id, @RequestBody Dto dto) {
        Dto updatedOrganization = getService().updateEntity(id, dto);
        return ResponseEntity.ok(updatedOrganization);
    }

    // DELETE an entity
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEntity(@PathVariable IdClass id) {
        getService().deleteEntity(id);
        return ResponseEntity.noContent().build();
    }
}