package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Generic.Parameterized.IntersectionTableRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchingService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public abstract class AbstractCrudControllerForIntersections<
        RowEntity extends Identifiable<U>,
        U,
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>,
        ColumnEntity extends Identifiable<I>,
        I
        > extends AbstractCrudBatchController<CellEntity, W, Long> {

    abstract protected IntersectionService<RowEntity, U, CellEntity, W, ColumnEntity, I> getIntersectionService();

    @Override
    protected BaseBatchingService<CellEntity, W, Long> getBatchingService() {
        return getIntersectionService();
    }

    @Override
    protected BaseService<CellEntity, W, Long> getService() {
        return getIntersectionService();
    }

    @PostMapping(value = "/intersectionTable")
    public ResponseEntity<?> getIntersectionTable(@RequestBody IntersectionTableRequestBody<U, I> rowIdColumnIdRequestBody) {
        return processResponseWithErrorHandling(
                () -> ResponseEntity.ok(
                        getIntersectionService().getIntersectionTable(
                                rowIdColumnIdRequestBody.idListTypeT(),
                                rowIdColumnIdRequestBody.idListTypeU())
                ),
                getExceptionResponseEntityFunction()
        );
    }
}
