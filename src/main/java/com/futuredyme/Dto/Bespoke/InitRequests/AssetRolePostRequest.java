package com.futuredyme.Dto.Bespoke.InitRequests;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@GenerateZodSchema
public record AssetRolePostRequest(@NotNull List<WorkTaskTypeDto> workTaskTypeExampleList, @NotNull AssetRoleTypeDto roleTypeExample, Float rating) implements RoleSuitabilityPostRequest<AssetRoleTypeDto> {
}
