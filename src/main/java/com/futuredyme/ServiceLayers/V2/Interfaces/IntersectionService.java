package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public interface IntersectionService<
        RowEntity extends Identifiable<U>,
        U,
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>,
        ColumnEntity extends Identifiable<I>,
        I
        > extends BaseService<CellEntity, W, Long>, BaseBatchingService<CellEntity, W, Long> {
    Map<U, List<W>> getIntersectionTable(@NotNull List<U> rowIdList, List<I> columnIdList);

    Map<U, List<W>> getFilteredIntersectionLists(@NotNull List<U> rowIdList, List<I> columnIdList);
    Map<U, List<W>> getRowLists(@NotNull List<U> rowIdList);
    Map<U, List<W>> getColumnLists(@NotNull List<I> columnIdList);


}
