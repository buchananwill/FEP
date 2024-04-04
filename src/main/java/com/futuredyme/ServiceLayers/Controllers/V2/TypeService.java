package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.TypeFor;
import org.apache.poi.ss.formula.functions.T;

public interface TypeService<
        Entity extends EntityWithType<Entity, TypeForE, DtoForType>,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends BaseService<TypeForE, DtoForType, Long>
{

}
