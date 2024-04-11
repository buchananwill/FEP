package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

public interface IntersectionService<
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>,
        RowEntity extends Identifiable<U>,
        U,
        ColumnEntity extends Identifiable<I>,
        I> extends BaseService<CellEntity, W, Long>, BaseBatchService<CellEntity, W, Long>  {
}
