package com.futuredyme.ServiceLayers.Dto.Interfaces;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;

public interface DtoWrapper<N extends SelfSerializing<N, W>, W extends DtoWrapper<N, W>> extends LongIdentifiable {
    W unWrapDto();

}
