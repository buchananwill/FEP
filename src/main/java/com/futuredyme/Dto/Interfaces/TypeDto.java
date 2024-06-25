package com.futuredyme.Dto.Interfaces;

import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;

public interface TypeDto<
        T extends SelfSerializing<T, D, Long> & TypeFor<?, T, D>,
        D extends DtoWrapper<T, D, Long> & TypeDto<T, D>
        > extends HasName, DtoWrapper<T, D, Long>, LongIdentifiable {
}
