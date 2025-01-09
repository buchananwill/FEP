package com.futuredyme.Dto.InitRequests;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTypeDto;

import org.jetbrains.annotations.NotNull;

import java.util.List;


public record ProviderRolePostRequest(
        @NotNull List<WorkTypeDto> workTaskTypeExampleList,
        @NotNull ProviderRoleTypeDto roleTypeExample,
        Float rating) implements RoleSuitabilityPostRequest<ProviderRoleTypeDto> {
}
