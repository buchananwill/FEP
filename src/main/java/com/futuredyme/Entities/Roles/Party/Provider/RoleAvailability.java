package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Time.CycleSubspan;

public interface RoleAvailability<T>  {
    AvailabilityCode getAvailabilityCode();

    boolean setAvailabilityCode(AvailabilityCode availabilityCode);

    boolean isAvailable();

    Long getRoleTypeId();

    Long getCycleSubspanId();

    Long getBaseEntityId();
}
