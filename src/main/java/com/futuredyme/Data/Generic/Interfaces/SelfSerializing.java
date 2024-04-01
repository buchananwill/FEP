package com.futuredyme.Data.Generic.Interfaces;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

public interface SelfSerializing<E extends SelfSerializing<E, D, I>, D extends DtoWrapper<E, D, I>, I> extends Identifiable<I> {

    D convertToDto();

}
