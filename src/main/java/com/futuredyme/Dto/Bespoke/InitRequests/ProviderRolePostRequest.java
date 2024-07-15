package com.futuredyme.Dto.Bespoke.InitRequests;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@GenerateZodSchema
public record ProviderRolePostRequest(
        @NotNull List<WorkTaskTypeDto> workTaskTypeExampleList,
        @NotNull ProviderRoleTypeDto roleTypeExample,
        Float rating) implements RoleSuitabilityPostRequest<ProviderRoleTypeDto> {
}
