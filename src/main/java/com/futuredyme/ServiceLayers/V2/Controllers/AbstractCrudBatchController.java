package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public abstract class AbstractCrudBatchController<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> extends AbstractCrudController<Entity, Dto, IdClass> {

    protected abstract BaseBatchService<Entity, Dto, IdClass> getBatchingService();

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


}
