package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Entities.Roles.AvailabilityCode;

public interface RoleAvailability {
    AvailabilityCode getAvailabilityCode();

    boolean setAvailabilityCode(AvailabilityCode availabilityCode);

    boolean isAvailable();

    Long getRoleTypeId();

    Long getCycleSubspanId();

    Long getBaseEntityId();
}
