package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskUnit;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class CycleSubspanManager {

    private static final Logger logger = LoggerFactory.getLogger(CycleSubspanManager.class);
    private boolean unSynced = true;

    private final WorkProject workProject;

    private final Map<CycleSubspan, WorkTaskUnit> cycleSubspanCache = new HashMap<>();
    private final Map<CycleSubspanGroup, WorkTask> cycleSubspanGroupWorkTaskSeriesMap = new HashMap<>();

    public CycleSubspanManager(WorkProject workProject) {
        this.workProject = workProject;
    }


    public boolean addTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        // Lazy initialization of the cached maps.
        syncMapToWorkProjectSeries();

        for (CycleSubspanJoin cycleSubspanJoin : cycleSubSpanGroup.getCycleSubspanJoins()) {
            if (cycleSubspanCache.containsKey(cycleSubspanJoin.getCycleSubspan())) {
                logger.warn(String.format("Attempting to add overlapping cycleSubspan: %s", workProject.toString()));
                return false;
            }
        }
        WorkTask workTask = new WorkTask(cycleSubSpanGroup, workProject);
        cycleSubspanGroupWorkTaskSeriesMap.put(cycleSubSpanGroup, workTask);
        workTask.getCycleSubspans()
                .forEach(workTaskSeriesUnit -> cycleSubspanCache.put(workTaskSeriesUnit, null)); // TODO remove the proxy system so we can make the task units and get rid of this hacky work around
        workProject.getWorkTask().add(workTask);
        return true;
    }

    /**
     * If the cycleSubspanCache is empty, we check whether the WorkProjectSeries has any existing allocation to load from the database.
     * Otherwise, we assume that the manager has jurisdiction over the state of the WorkProjectSeries' allocations.
     * */
    private void syncMapToWorkProjectSeries() {
        if (cycleSubspanCache.isEmpty() && unSynced) {
            logger.debug("Syncing cycleSubspanCache");
            for (WorkTask workTask : workProject.getWorkTask()) {
                cycleSubspanGroupWorkTaskSeriesMap.put(workTask.getCycleSubspanGroup(), workTask);
                for (WorkTaskUnit workTaskUnit : workTask.getWorkTaskUnits()) {
                    cycleSubspanCache.put(workTaskUnit.getCycleSubspan(), workTaskUnit);
                }
            }
            unSynced = false;
        }
    }

    public boolean removeTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        WorkTask removedTaskSeries = cycleSubspanGroupWorkTaskSeriesMap.remove(cycleSubSpanGroup);
        boolean taskWasRemoved = removedTaskSeries != null;
        if (taskWasRemoved) {
            workProject.getWorkTask().remove(removedTaskSeries);
            removedTaskSeries.getCycleSubspans()
                    .forEach(workTaskSeriesUnit -> cycleSubspanCache.remove(workTaskSeriesUnit, null)); // TODO see comment above!
            removedTaskSeries.setWorkProject(null);
            removedTaskSeries.setCycleSubspanGroup(null);
        }
        return taskWasRemoved;
    }

    public Set<CycleSubspan> getCycleSubspanSetView() {
        syncMapToWorkProjectSeries();
        return Collections.unmodifiableSet(cycleSubspanCache.keySet());
    }

    public Collection<WorkTask> getWorkTaskSeriesSetView() {
        syncMapToWorkProjectSeries();
        return Collections.unmodifiableCollection(cycleSubspanGroupWorkTaskSeriesMap.values());
    }
}
