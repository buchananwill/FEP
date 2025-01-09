package com.futuredyme.Dto.InitRequests;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;

import java.util.List;

public interface RoleSuitabilityPostRequest<T> {
    List<WorkTypeDto> workTaskTypeExampleList();

    T roleTypeExample();

    Float rating();
}
