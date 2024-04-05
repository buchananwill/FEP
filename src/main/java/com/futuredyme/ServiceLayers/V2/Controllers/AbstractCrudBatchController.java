package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

public abstract class AbstractCrudBatchController<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> extends AbstractCrudController<Entity, Dto, IdClass> {

    abstract BaseBatchingService<Entity, Dto, IdClass> getBatchingService();

    @PostMapping
    public ResponseEntity<?> createEntitiesFromDtoList(List<Dto> dtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
        () -> ResponseEntity.ok(getBatchingService().createEntitiesFromDtoList(dtoList)),
                getExceptionResponseEntityFunction()
        );
    }
    @PutMapping
    public ResponseEntity<?> putEntitiesFromDtoList(List<Dto> dtoList) {
        return AbstractCrudController.processResponseWithErrorHandling(
        () -> ResponseEntity.ok(getBatchingService().updateEntitiesFromDtoList(dtoList)),
                getExceptionResponseEntityFunction()
        );
    }
    @DeleteMapping
    public ResponseEntity<?> deleteEntitiesFromDtoList(List<IdClass> idList) {
        return AbstractCrudController.processResponseWithErrorHandling(
        () -> {
            getBatchingService().deleteEntitiesFromIdList(idList);
            return ResponseEntity.ok().build();
        },
                getExceptionResponseEntityFunction()
        );
    }


}
