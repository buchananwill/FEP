package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.HashMap;
import java.util.Map;

public class FlexibleEntryToken<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>>  extends EntryToken<T, W>{

    public CycleSubspanGroup getOptimalGroup(CycleSubspanGroup cycleSubspanGroup) {
        return optimalGroupMap.get(cycleSubspanGroup);
    }

    private final Map<CycleSubspanGroup, CycleSubspanGroup> optimalGroupMap = new HashMap<>();

    public EntryToken<T, W> getEntryToken() {
        return taskRequest.getEntryToken();
    }

    public TaskRequest<T, W> getTaskRequest() {
        return taskRequest;
    }

    private final TaskRequest<T,W> taskRequest;

    public FlexibleEntryToken(int sizeOfThisToken, TaskRequest<T, W> originalRequest) {
        super(sizeOfThisToken);
        this.taskRequest = originalRequest;
    }

    public void addOptimalMapping(CycleSubspanGroup cycleSubspanGroup, CycleSubspanGroup optimalGroup) {
        this.optimalGroupMap.put(cycleSubspanGroup, optimalGroup);
    }
}
