package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public interface TriIntersectionService<
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<RowIdClass, ColumnIdClass>,
        RowEntity extends Identifiable<RowIdClass>,
        RowIdClass,
        ColumnEntity extends Identifiable<ColumnIdClass>,
        ColumnIdClass,
        Layer extends Identifiable<LayerIdClass>,
        LayerIdClass> extends IntersectionService<CellEntity, W, RowEntity, RowIdClass, ColumnEntity, ColumnIdClass> {

    Map<RowIdClass, List<W>> getIntersectionTable(@NotNull List<RowIdClass> rowIdList, List<ColumnIdClass> columnIdList, LayerIdClass layerId);

    Map<RowIdClass, List<W>> getFilteredIntersectionLists(List<RowIdClass> rowIdList, List<ColumnIdClass> columnIdList, LayerIdClass layerId);

    Map<RowIdClass, List<W>> getRowLists(List<RowIdClass> rowIdList, LayerIdClass layerId);

    Map<RowIdClass, List<W>> getColumnLists(List<ColumnIdClass> columnIdList, LayerIdClass layerId);
}
