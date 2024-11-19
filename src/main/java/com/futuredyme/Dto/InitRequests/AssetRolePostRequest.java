package com.futuredyme.Dto.InitRequests;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;

import org.jetbrains.annotations.NotNull;

import java.util.List;


public record AssetRolePostRequest(@NotNull List<WorkTaskTypeDto> workTaskTypeExampleList, @NotNull AssetRoleTypeDto roleTypeExample, Float rating) implements RoleSuitabilityPostRequest<AssetRoleTypeDto> {
}
