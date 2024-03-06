package com.futuredyme.Data.Generic.Interfaces;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

public interface SelfSerializing<T extends SelfSerializing<T, U>, U extends DtoWrapper<T, U>> {

    U convertToDto();

}
