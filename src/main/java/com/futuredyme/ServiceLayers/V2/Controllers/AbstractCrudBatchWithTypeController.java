package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

public abstract class AbstractCrudBatchWithTypeController<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForE, DtoForType>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractCrudControllerWithType<Entity, Dto, IdClass, TypeForE, DtoForType>{

    abstract BatchWithTypeService<Entity, Dto, IdClass, TypeForE, DtoForType> getBatchingService();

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
