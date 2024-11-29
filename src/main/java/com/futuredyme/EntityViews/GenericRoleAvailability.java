package com.futuredyme.EntityViews;

import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import lombok.Getter;

@Getter
public class GenericRoleAvailability implements RoleAvailability {

    private final Long roleTypeId;
    private final Long cycleSubspanId;
    private final Long baseEntityId;
    private AvailabilityCode availabilityCode;

    public GenericRoleAvailability(Long roleTypeId, Long cycleSubspanId, Long baseEntityId) {
        this.roleTypeId = roleTypeId;
        this.cycleSubspanId = cycleSubspanId;
        this.baseEntityId = baseEntityId;
    }

    @Override
    public AvailabilityCode getAvailabilityCode() {
        return availabilityCode;
    }

    @Override
    public boolean setAvailabilityCode(AvailabilityCode availabilityCode) {
        if (availabilityCode.equals(this.availabilityCode)) {
            return false;
        }
        this.availabilityCode = availabilityCode;
        return true;
    }

    @Override
    public boolean isAvailable() {
        return availabilityCode.equals(AvailabilityCode.TRUE);
    }


    public static GenericRoleAvailability create(RoleAvailability roleAvailability) {
        return new GenericRoleAvailability(
                roleAvailability.getRoleTypeId(),
                roleAvailability.getCycleSubspanId(),
                roleAvailability.getBaseEntityId()
        );
    }
}
