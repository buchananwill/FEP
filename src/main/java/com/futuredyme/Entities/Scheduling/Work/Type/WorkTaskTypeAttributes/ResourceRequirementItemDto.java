package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;

import java.io.Serializable;

/**
 * DTO for {@link ResourceRequirementItem}
 */
public record ResourceRequirementItemDto(Long workTaskTypeResourceRequirementId, ProviderRoleTypeDto providerRoleType,
                                         AssetRoleTypeDto assetRoleType, Integer numberRequired,
                                         Long id) implements Serializable, DtoWrapper<ResourceRequirementItem, ResourceRequirementItemDto, Long> {
  @Override
  public ResourceRequirementItemDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}