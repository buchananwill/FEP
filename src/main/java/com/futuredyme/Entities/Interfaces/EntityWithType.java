package com.futuredyme.Entities.Interfaces;

import com.futuredyme.Dto.Interfaces.TypeDto;

public interface EntityWithType<E extends EntityWithType<E,T, DT>,T extends TypeFor<E,T, DT>, DT extends TypeDto<T, DT>> {

    T getType();

    void setType(T type);

}
