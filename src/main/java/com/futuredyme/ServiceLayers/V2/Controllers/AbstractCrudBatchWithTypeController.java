package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchingService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public abstract class AbstractCrudBatchWithTypeController<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForE, DtoForType>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractCrudControllerWithType<Entity, Dto, IdClass, TypeForE, DtoForType>{

    protected abstract BatchWithTypeService<Entity, Dto, IdClass, TypeForE, DtoForType> getBatchingService();

    protected abstract BaseBatchingService<TypeForE, DtoForType, Long> getTypeBatchingService();


    @PostMapping("/batch")
    public ResponseEntity<?> createEntitiesFromDtoList(@RequestBody List<Dto> dtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getBatchingService().createEntitiesFromDtoList(dtoList)),
                getExceptionResponseEntityFunction()
        );
    }
    @PutMapping
    public ResponseEntity<?> putEntitiesFromDtoList(@RequestBody List<Dto> dtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getBatchingService().updateEntitiesFromDtoList(dtoList)),
                getExceptionResponseEntityFunction()
        );
    }
    @DeleteMapping
    public ResponseEntity<?> deleteEntitiesFromDtoList(@RequestBody List<IdClass> idList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    getBatchingService().deleteEntitiesFromIdList(idList);
                    return ResponseEntity.ok().build();
                },
                getExceptionResponseEntityFunction()
        );
    }

    // POST: Create types in batch
    @PostMapping("/types/batch")
    public ResponseEntity<?> createTypesFromDtoList(@RequestBody List<DtoForType> typeDtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getTypeBatchingService().createEntitiesFromDtoList(typeDtoList)),
                getExceptionResponseEntityFunction()
        );
    }

    // PUT: Update types in batch
    @PutMapping("/types/batch")
    public ResponseEntity<?> updateTypesFromDtoList(@RequestBody List<DtoForType> typeDtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getTypeBatchingService().updateEntitiesFromDtoList(typeDtoList)),
                getExceptionResponseEntityFunction()
        );
    }

    // DELETE: Delete types in batch
    @DeleteMapping("/types/batch")
    public ResponseEntity<?> deleteTypesFromIdList(@RequestBody List<Long> typeIdList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    getTypeBatchingService().deleteEntitiesFromIdList(typeIdList);
                    return ResponseEntity.ok().build();
                },
                getExceptionResponseEntityFunction()
        );
    }


}
