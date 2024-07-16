package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public interface BiIntersectionService<
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity>, W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>, RowEntity extends Identifiable<U>,
        U,
        ColumnEntity extends Identifiable<I>,
        I
        > extends IntersectionService<CellEntity, W, RowEntity, U, ColumnEntity, I>{
    Map<U, List<W>> getIntersectionTable(@NotNull List<U> rowIdList, List<I> columnIdList);

    GenericTableRecord<Object, Object, W, U, I, Long, Long> getGenericDtoTable(@NotNull List<U> rowIdList);

    Map<U, List<W>> getFilteredIntersectionLists(@NotNull List<U> rowIdList, List<I> columnIdList);
    Map<U, List<W>> getRowLists(@NotNull List<U> rowIdList);
    Map<U, List<W>> getColumnLists(@NotNull List<I> columnIdList);


}
