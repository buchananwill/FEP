package com.futuredyme.Data.Domain.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.Generic.Roles.Party.RoleAvailability;

import java.util.Objects;

public class WorkshopTimeUnit implements Worker<WorkshopProjectBuilder, WorkshopTime> {

    public RoleAvailability getProviderAvailability() {
        return roleAvailability;
    }

    private final RoleAvailability roleAvailability;

    public WorkshopTimeUnit(RoleAvailability roleAvailability) {
        this.roleAvailability = roleAvailability;
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        return null;
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkshopTimeUnit that = (WorkshopTimeUnit) o;
        return Objects.equals(roleAvailability, that.getProviderAvailability());
    }

    @Override
    public int hashCode() {
        return Objects.hash(roleAvailability);
    }
}
