package com.futuredyme.ServiceLayers.Dto.Interfaces;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;

public interface DtoWrapper<E extends SelfSerializing<E, D, I>, D extends DtoWrapper<E, D, I>, I> extends Identifiable<I> {
    D unWrapDto();

}
