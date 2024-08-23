package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public abstract class AbstractCrudBatchWithTypeController<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForE, DtoForType>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractCrudControllerWithType<Entity, Dto, IdClass, TypeForE, DtoForType>{

    protected abstract BatchWithTypeService<Entity, Dto, IdClass, TypeForE, DtoForType> getBatchingService();

    protected abstract BaseBatchService<TypeForE, DtoForType, Long> getTypeBatchingService();


    @PostMapping()
    public ResponseEntity<List<Dto>> createEntitiesFromDtoList(@RequestBody List<Dto> dtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getBatchingService().createSaveAndFlushEntitiesFromDtoList(dtoList)),
                getExceptionResponseEntityFunction(getLogger())
        );
    }



    @GetMapping("/listByType")
    public ResponseEntity<List<Dto>> getEntitiesByTypeIdList(@RequestParam List<Long> id) {
        return processResponseWithDefaultErrorHandling(
                () -> {
                    List<Dto> dtoListByTypeIdList = getBaseWithTypeService().getDtoListByTypeIdList(id);
                    return ResponseEntity.ok(dtoListByTypeIdList);
                },
                getLogger()
        );
    }

    @PutMapping
    public ResponseEntity<List<Dto>> putEntitiesFromDtoList(@RequestBody List<Dto> dtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getBatchingService().updateEntitiesFromDtoListAndSave(dtoList)),
                getExceptionResponseEntityFunction(getLogger())

        );
    }
    @DeleteMapping
    public ResponseEntity<List<IdClass>> deleteEntitiesFromDtoList(@RequestBody List<IdClass> idList) {
        return AbstractCrudController.processResponseWithDefaultErrorHandling(
                () -> {
                    getBatchingService().deleteEntitiesFromIdList(idList);
                    return ResponseEntity.ok(idList);
                },
                getLogger()
        );
    }

    // POST: Create types in batch
    @PostMapping("/types")
    public ResponseEntity<List<DtoForType>> createTypesFromDtoList(@RequestBody List<DtoForType> typeDtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getTypeBatchingService().createSaveAndFlushEntitiesFromDtoList(typeDtoList)),
                getExceptionResponseEntityFunction(getLogger())
        );
    }

    // PUT: Update types in batch
    @PutMapping("/types/batch")
    public ResponseEntity<List<DtoForType>> updateTypesFromDtoList(@RequestBody List<DtoForType> typeDtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(getTypeBatchingService().updateEntitiesFromDtoListAndSave(typeDtoList)),
                getExceptionResponseEntityFunction(getLogger())
        );
    }

    // DELETE: Delete types in batch
    @DeleteMapping("/types/batch")
    public ResponseEntity<List<Long>> deleteTypesFromIdList(@RequestBody List<Long> typeIdList) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    getTypeBatchingService().deleteEntitiesFromIdList(typeIdList);
                    return ResponseEntity.ok(typeIdList);
                },
                getExceptionResponseEntityFunction(getLogger())
        );
    }


}
