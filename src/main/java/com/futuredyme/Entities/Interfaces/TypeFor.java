package com.futuredyme.Entities.Interfaces;

import com.futuredyme.Dto.Interfaces.TypeDto;

import java.util.Collection;

public interface TypeFor<
        E extends EntityWithType<E,T, DtoForType>,
        T extends TypeFor<E,T, DtoForType>,
        DtoForType extends TypeDto<T, DtoForType>>
        extends Nameable, LongIdentifiable, SelfSerializing<T, DtoForType, Long> {

    Collection<E> getEntities();
}
