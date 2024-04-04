package com.futuredyme.Dto.Interfaces;

import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

import java.io.Serializable;

public interface DtoWrapper<E extends SelfSerializing<E, D, I>, D extends DtoWrapper<E, D, I>, I> extends Identifiable<I>, Serializable {
    D unWrapDto();

}
