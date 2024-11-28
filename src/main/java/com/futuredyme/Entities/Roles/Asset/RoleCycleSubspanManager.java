package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.Collection;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class RoleCycleSubspanManager {

    private final Supplier<Collection<? extends RoleAvailability<?>>> roleAvailabilities;

    private final Supplier<Collection<WorkTaskSeriesResourceRequirementItem>> workTaskSeriesResourceRequirementItems;

    public RoleCycleSubspanManager(Supplier<Collection<? extends RoleAvailability<?>>> roleAvailabilities, Supplier<Collection<WorkTaskSeriesResourceRequirementItem>> workTaskSeriesResourceRequirementItems) {
        this.roleAvailabilities = roleAvailabilities;
        this.workTaskSeriesResourceRequirementItems = workTaskSeriesResourceRequirementItems;
    }



    public Set<Long> getAllowableCycleSubspans() {
        return roleAvailabilities.get().stream()
                .filter(RoleAvailability::isAvailable)
                .map(RoleAvailability::getCycleSubspanId)
                .collect(Collectors.toSet());
    }


    public Set<Long> getAllocatedCycleSubspans(Schedule schedule) {
        return workTaskSeriesResourceRequirementItems.get()
                .stream()
                .map(WorkTaskSeriesResourceRequirementItem::getWorkTaskSeries)
                .filter(wts -> wts.getSchedule().equals(schedule))
                .map(WorkTaskSeries::getCycleSubspans)
                .flatMap(Collection::stream)
                .map(CycleSubspan::getId)
                .collect(Collectors.toSet());
    }
}
