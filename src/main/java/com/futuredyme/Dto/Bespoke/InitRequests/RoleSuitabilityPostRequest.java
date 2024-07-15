package com.futuredyme.Dto.Bespoke.InitRequests;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;

import java.util.List;

public interface RoleSuitabilityPostRequest<T> {
    List<WorkTaskTypeDto> workTaskTypeExampleList();

    T roleTypeExample();

    Float rating();
}
