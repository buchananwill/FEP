package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailability;
import org.json.JSONPropertyIgnore;

import java.io.Serializable;

/**
 * DTO for {@link AssetRoleAvailability}
 */
public record AssetRoleAvailabilityDto(
        Long id,
        Long assetRoleId,
        Long assetId,
        Long cycleSubspanId,
        Integer availabilityCode
) implements Serializable, DtoWrapper<AssetRoleAvailability, AssetRoleAvailabilityDto, Long>, IntersectionDto<Long, Long>, RoleAvailabilityDto {
  public static AssetRoleAvailabilityDto extract(AssetRoleAvailability assetRoleAvailability) {
    return new AssetRoleAvailabilityDto(
            assetRoleAvailability.getId(),
            assetRoleAvailability.getAssetRole().getId(),
            assetRoleAvailability.getAsset().getId(),
            assetRoleAvailability.getCycleSubspan().getId(),
            assetRoleAvailability.getAvailabilityCode().ordinal()
    );
  }

  @Override
  @JSONPropertyIgnore
  public Integer getAvailabilityCode() {
    return availabilityCode();
  }

  @Override
  @JSONPropertyIgnore
  public Long getCycleSubspanId() {
    return cycleSubspanId();
  }

  @Override
  public AssetRoleAvailabilityDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id();
  }

  @JSONPropertyIgnore
  @Override
  public Long getIdEntityA() {
    return assetRoleId();
  }

  @JSONPropertyIgnore
  @Override
  public Long getIdEntityB() {
    return cycleSubspanId();
  }

  @Override
  public Long getBaseEntityId() {
    return assetId();
  }

  @Override
  public Long getRoleEntityId() {
    return assetRoleId();
  }

  @Override
  public String getType() {
    return "asset";
  }
}