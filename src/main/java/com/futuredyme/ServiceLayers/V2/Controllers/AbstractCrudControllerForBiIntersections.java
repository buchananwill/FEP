package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.Parameterized.IntersectionTableRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Applies strictly to entities where each intersection allows only a single instance.
 * */
public abstract class AbstractCrudControllerForBiIntersections<
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>,
        RowEntity extends Identifiable<U>,
        U,
        ColumnEntity extends Identifiable<I>,
        I
        > extends AbstractCrudBatchController<CellEntity, W, Long> {

    abstract protected BiIntersectionService<CellEntity, W, RowEntity, U, ColumnEntity, I> getIntersectionService();

    @Override
    protected BaseBatchService<CellEntity, W, Long> getBatchingService() {
        return getIntersectionService();
    }

    @Override
    protected BaseService<CellEntity, W, Long> getBaseService() {
        return getIntersectionService();
    }
    /**
     * Returns a full table, with each row equal length and padded with transient values.
     * */
    @Transactional(readOnly = true)
    @PostMapping(value = "/intersectionTable")
    public ResponseEntity<?> getIntersectionTable(@RequestBody IntersectionTableRequestBody<U, I> rowIdColumnIdRequestBody) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(
                        getIntersectionService().getIntersectionTable(
                                rowIdColumnIdRequestBody.idListTypeT(),
                                rowIdColumnIdRequestBody.idListTypeU())),
                getLogger()
        );
    }


    /**
     * Returns the rows for the give row IDs, but without guarantees about row length or transient values.
     * */
    @Transactional(readOnly = true)
    @PostMapping(value = "/byRowIdList")
    public ResponseEntity<?> getCellListsByRowIdList(@RequestBody List<U> rowIdList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(
                        getIntersectionService().getRowLists(rowIdList)
                ),
                getLogger()
        );
    }

    /**
     * Returns all rows filtered to only include the given columns, but without transient padding.
     * */
    @Transactional(readOnly = true)
    @PostMapping(value = "/byColumnIdList")
    public ResponseEntity<?> getCellListsByColumnIdList(@RequestBody List<I> columnIdList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(
                        getIntersectionService().getColumnLists(columnIdList)
                ),
                getLogger()
        );
    }

    /**
     * Returns the given rows filtered to only include the given columns, but without transient padding.
     * */
    @Transactional(readOnly = true)
    @PostMapping(value = "/byRowIdListAndColumnIdList")
    public ResponseEntity<?> getCellListsByRowIdListAndColumnIdList(@RequestBody IntersectionTableRequestBody<U, I> rowIdColumnIdRequestBody) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(
                        getIntersectionService().getFilteredIntersectionLists(
                                rowIdColumnIdRequestBody.idListTypeT(),
                                rowIdColumnIdRequestBody.idListTypeU()
                        )
                ),
                getLogger()
        );
    }

    /**
     * Returns the given rows filtered to only include the given columns, but without transient padding.
     *
     * @return {@link GenericTableRecord}
     */
    @Transactional(readOnly = true)
    @PostMapping(value = "/dtoTableByRowListAndColumnList")
    public ResponseEntity<GenericTableRecord<Object, Object, W, U, I, Long, Long>> getGenericDtoTable(@RequestBody List<U> rowIdList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(
                        getIntersectionService().getGenericDtoTable(
                                rowIdList
                        )
                ),
                getLogger()
        );
    }


}
