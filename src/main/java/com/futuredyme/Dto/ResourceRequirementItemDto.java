package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;

import javax.annotation.Nullable;
import java.io.Serializable;

/**
 * DTO for {@link ResourceRequirementItem}
 */
public record ResourceRequirementItemDto(
        Long workTaskTypeId,
        @Nullable
        ProviderRoleTypeDto providerRoleType,
        @Nullable
        AssetRoleTypeDto assetRoleType,
        Long id
) implements Serializable, DtoWrapper<ResourceRequirementItem, ResourceRequirementItemDto, Long> {
  @Override
  public ResourceRequirementItemDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}