package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public abstract class AbstractCrudControllerWithType<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForE, DtoForType>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractCrudController<Entity, Dto, IdClass> {

    protected abstract TypeService<Entity, TypeForE, DtoForType> getTypeService();

    protected abstract BaseWithTypeService<Entity, Dto, IdClass, TypeForE, DtoForType> getBaseWithTypeService();

    @Override
    protected BaseService<Entity, Dto, IdClass> getBaseService() {
        return getBaseWithTypeService();
    }

    // GET a single type by ID
    @GetMapping("/types/{id}")
    public ResponseEntity<?> getEntityType(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(getTypeService().getDtoById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET all, no pagination.
    @GetMapping("/types/listAll")
    public ResponseEntity<?> getAllTypes() {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(getBaseService().getDtoList())
        );

    }

    // POST a new type
    @PostMapping("/types/create")
    public ResponseEntity<?> createEntityType(@RequestBody DtoForType entityTypeDto) {
        DtoForType entityTypeDtoResponse = getTypeService().createEntity(entityTypeDto);
        return ResponseEntity.ok(entityTypeDtoResponse);
    }

    // PUT update an existing type
    @PutMapping("/types/{id}")
    public ResponseEntity<?> updateEntityType(@PathVariable Long id, @RequestBody DtoForType dto) {
        DtoForType updatedEntityType = getTypeService().putEntity(id, dto);
        return ResponseEntity.ok(updatedEntityType);
    }

    // DELETE a type
    @DeleteMapping("/types/{id}")
    public ResponseEntity<?> deleteEntityType(@PathVariable Long id) {
        getTypeService().deleteEntity(id);
        return ResponseEntity.noContent().build();
    }

    // In AbstractCrudControllerWithType.java

    // GET a paginated list of types
    @GetMapping("/types")
    public ResponseEntity<?> getTypesPage(@PageableDefault Pageable pageable) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getTypeService().getDtoPage(pageable)),
                e -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage())
        );
    }


}
