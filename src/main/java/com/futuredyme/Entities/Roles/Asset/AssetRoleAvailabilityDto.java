package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Roles.AvailabilityCode;

import java.io.Serializable;

/**
 * DTO for {@link AssetRoleAvailability}
 */
public record AssetRoleAvailabilityDto(Long id, Long assetRoleId, Long assetId, Long cycleSubspanId,
                                       AvailabilityCode availabilityCode) implements Serializable, DtoWrapper<AssetRoleAvailability, AssetRoleAvailabilityDto, Long> {
  public static AssetRoleAvailabilityDto extract(AssetRoleAvailability assetRoleAvailability) {
    return new AssetRoleAvailabilityDto(
            assetRoleAvailability.getId(),
            assetRoleAvailability.getAssetRole().getId(),
            assetRoleAvailability.getAsset().getId(),
            assetRoleAvailability.getCycleSubspan().getId(),
            assetRoleAvailability.getAvailabilityCode()
    );
  }

  @Override
  public AssetRoleAvailabilityDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }
}