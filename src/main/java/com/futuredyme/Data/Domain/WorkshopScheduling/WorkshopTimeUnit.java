package com.futuredyme.Data.Domain.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRoleAvailability;

import java.util.Objects;

public class WorkshopTimeUnit implements Worker<WorkshopProjectBuilder, WorkshopTime> {

    public ProviderRoleAvailability getProviderAvailability() {
        return providerRoleAvailability;
    }

    private final ProviderRoleAvailability providerRoleAvailability;

    public WorkshopTimeUnit(ProviderRoleAvailability providerRoleAvailability) {
        this.providerRoleAvailability = providerRoleAvailability;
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
        return Objects.equals(providerRoleAvailability, that.getProviderAvailability());
    }

    @Override
    public int hashCode() {
        return Objects.hash(providerRoleAvailability);
    }
}
