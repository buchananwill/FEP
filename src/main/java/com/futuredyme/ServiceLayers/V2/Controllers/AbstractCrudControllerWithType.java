package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<DtoForType> getEntityType(@PathVariable Long id) {
        return processResponseWithNotFoundSadPath(() -> ResponseEntity.ok(getTypeService().getDtoById(id)), getLogger());
    }

    // GET all, no pagination.
    @GetMapping("/types/listAll")
    public ResponseEntity<List<DtoForType>> getAllTypes() {
        return processResponseWithNotFoundSadPath(() -> ResponseEntity.ok(getTypeService().getDtoList()), getLogger());
    }

    // POST a new type
    @PostMapping("/types/create")
    public ResponseEntity<DtoForType> createEntityType(@RequestBody DtoForType entityTypeDto) {
        return processResponseWithErrorHandling(() -> {
            DtoForType responseDto = getTypeService().createEntity(entityTypeDto);
            return ResponseEntity.ok(responseDto);
        }, getConflictResponseEntityFunction(getLogger()));
    }

    // PUT update an existing type
    @PutMapping("/types/{id}")
    public ResponseEntity<DtoForType> updateEntityType(@PathVariable Long id, @RequestBody DtoForType dto) {
        return processResponseWithDefaultErrorHandling(() -> {
        DtoForType updatedEntityType = getTypeService().putEntity(id, dto);
        return ResponseEntity.ok(updatedEntityType);
        }, getLogger());
    }

    // DELETE a type
    @DeleteMapping("/types/{id}")
    public ResponseEntity<Long> deleteEntityType(@PathVariable Long id) {
        return processResponseWithDefaultErrorHandling(
                () -> {
                    getTypeService().deleteEntity(id);
                            return ResponseEntity.ok(id);
                },
                getLogger()
        );
    }



    // GET a paginated list of types
    @GetMapping("/types")
    public ResponseEntity<Page<DtoForType>> getTypesPage(@PageableDefault Pageable pageable) {
        return AbstractCrudController.processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(getTypeService().getDtoPage(pageable)),
                getLogger()
        );
    }

    /**
     * Accepts a request body of example DTOs for the TYPE.
     * */
    @PostMapping("/types/listByExampleList")
    public ResponseEntity<List<DtoForType>> getTypeEntitiesFromExampleListBody(@RequestBody List<DtoForType> exampleList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(getTypeService().getDtosFromExampleList(exampleList)),
                getLogger()
        );
    }


}
