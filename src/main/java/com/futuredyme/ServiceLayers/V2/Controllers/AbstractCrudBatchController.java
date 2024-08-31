package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public abstract class AbstractCrudBatchController<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> extends AbstractCrudController<Entity, Dto, IdClass> {

    protected abstract BaseBatchService<Entity, Dto, IdClass> getBatchingService();

    @PostMapping
    public ResponseEntity<List<Dto>> createEntitiesFromDtoList(@RequestBody List<Dto> dtoList) {
        return processResponseWithErrorHandling(
        () -> ResponseEntity.ok(getBatchingService().createSaveAndFlushEntitiesFromDtoList(dtoList)),
                getExceptionResponseEntityFunction(getLogger())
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


}
