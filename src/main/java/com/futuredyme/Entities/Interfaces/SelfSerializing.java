package com.futuredyme.Entities.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;

public interface SelfSerializing<E extends SelfSerializing<E, D, I>, D extends DtoWrapper<E, D, I>, I> extends Identifiable<I> {

    D convertToDto();

}
