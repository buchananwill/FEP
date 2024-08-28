package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

public interface RoleAvailabilityDto extends LongIdentifiable {
    Integer getAvailabilityCode();
    Long getCycleSubspanId();
    Long getBaseEntityId();
    Long getRoleEntityId();
    String getType();
}
