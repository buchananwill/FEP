package com.futuredyme.DomainData.EducationScheduling.Carousel;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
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

    private Map<CycleSubspanGroup, CycleSubspanGroup> optimalGroupMap = new HashMap<>();

    public EntryToken<T, W> getEntryToken() {
        return taskRequest.getEntryToken();
    }

    public TaskRequest<T, W> getTaskRequest() {
        return taskRequest;
    }

    private final TaskRequest<T,W> taskRequest;


    /**
     * With serial numbers - a traceable audit trail for the allocation process.
     *
     */
    public FlexibleEntryToken(int sizeOfThisToken, TaskRequest<T, W> taskRequest) {
        super(sizeOfThisToken);
        this.taskRequest = taskRequest;
    }

    public void addOptimalMapping(CycleSubspanGroup cycleSubspanGroup, CycleSubspanGroup optimalGroup) {
        this.optimalGroupMap.put(cycleSubspanGroup, optimalGroup);
    }
}
