package com.futuredyme.Data.Domain.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.Generic.Roles.Party.ProviderAvailability;

import java.util.Objects;

public class WorkshopTimeUnit implements Worker<WorkshopProjectBuilder, WorkshopTime> {

    public ProviderAvailability getProviderAvailability() {
        return providerAvailability;
    }

    private final ProviderAvailability providerAvailability;

    public WorkshopTimeUnit(ProviderAvailability providerAvailability) {
        this.providerAvailability = providerAvailability;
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
        return Objects.equals(providerAvailability, that.getProviderAvailability());
    }

    @Override
    public int hashCode() {
        return Objects.hash(providerAvailability);
    }
}
