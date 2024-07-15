package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;

import java.util.*;

public class CycleSubspanManager {
    private final WorkProjectSeries workProjectSeries;

    private final Map<CycleSubspan, WorkTaskSeriesUnit> cycleSubspanCache = new HashMap<>();
    private final Map<CycleSubspanGroup, WorkTaskSeries> cycleSubspanGroupWorkTaskSeriesMap = new HashMap<>();

    public CycleSubspanManager(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }


    public boolean addTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        // Lazy initialization of the cached maps.
        syncMapToWorkProjectSeries();

        for (CycleSubspanJoin cycleSubspanJoin : cycleSubSpanGroup.getCycleSubspanJoins()) {
            if (cycleSubspanCache.containsKey(cycleSubspanJoin.getCycleSubspan())) return false;
        }
        WorkTaskSeries workTaskSeries = new WorkTaskSeries(cycleSubSpanGroup, workProjectSeries.getProviderPartyRoleProxy(), workProjectSeries);
        cycleSubspanGroupWorkTaskSeriesMap.put(cycleSubSpanGroup, workTaskSeries);
        workTaskSeries.getCycleSubspans()
                .forEach(workTaskSeriesUnit -> cycleSubspanCache.put(workTaskSeriesUnit, null)); // TODO remove the proxy system so we can make the task units and get rid of this hacky work around
        workProjectSeries.getWorkTaskSeries().add(workTaskSeries);
        return true;
    }

    /**
     * If the cycleSubspanCache is empty, we check whether the WorkProjectSeries has any existing allocation to load from the database.
     * Otherwise, we assume that the manager has jurisdiction over the state of the WorkProjectSeries' allocations.
     * */
    private void syncMapToWorkProjectSeries() {
        if (cycleSubspanCache.isEmpty()) {
            for (WorkTaskSeries workTaskSeries : workProjectSeries.getWorkTaskSeries()) {
                cycleSubspanGroupWorkTaskSeriesMap.put(workTaskSeries.getCycleSubSpanGroup(), workTaskSeries);
                for (WorkTaskSeriesUnit workTaskSeriesUnit : workTaskSeries.getWorkTaskSeriesUnits()) {
                    cycleSubspanCache.put(workTaskSeriesUnit.getCycleSubspan(), workTaskSeriesUnit);
                }
            }

        }
    }

    public boolean removeTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        WorkTaskSeries removedTaskSeries = cycleSubspanGroupWorkTaskSeriesMap.remove(cycleSubSpanGroup);
        if (removedTaskSeries != null) {
            workProjectSeries.getWorkTaskSeries().remove(removedTaskSeries);
            removedTaskSeries.getCycleSubspans()
                    .forEach(workTaskSeriesUnit -> cycleSubspanCache.remove(workTaskSeriesUnit, null)); // TODO see comment above!
            removedTaskSeries.setWorkProjectSeries(null);
            removedTaskSeries.setCycleSubSpanGroup(null);
        }
        return removedTaskSeries != null;
    }

    public Set<CycleSubspan> getCycleSubspanSetView() {
        syncMapToWorkProjectSeries();
        return Collections.unmodifiableSet(cycleSubspanCache.keySet());
    }

    public Collection<WorkTaskSeries> getWorkTaskSeriesSetView() {
        syncMapToWorkProjectSeries();
        return Collections.unmodifiableCollection(cycleSubspanGroupWorkTaskSeriesMap.values());
    }
}
