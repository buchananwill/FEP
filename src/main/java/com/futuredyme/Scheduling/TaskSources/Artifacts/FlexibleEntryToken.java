package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.HashMap;
import java.util.Map;

public class FlexibleEntryToken<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>>  extends EntryToken<T, W>{

    private final Map<CycleSubspanGroupIndexDto, CycleSubspanGroupIndexDto> optimalGroupMap = new HashMap<>();
    private final TaskRequest<T,W> taskRequest;

    public FlexibleEntryToken(int sizeOfThisToken, TaskRequest<T, W> originalRequest) {
        super(sizeOfThisToken);
        this.taskRequest = originalRequest;
    }

    public CycleSubspanGroupIndexDto getOptimalGroup(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        return optimalGroupMap.get(cycleSubspanGroup);
    }

    public EntryToken<T, W> getEntryToken() {
        return taskRequest.getEntryToken();
    }

    public TaskRequest<T, W> getTaskRequest() {
        return taskRequest;
    }

    public void addOptimalMapping(CycleSubspanGroupIndexDto cycleSubspanGroup, CycleSubspanGroupIndexDto optimalSubGroup) {
        this.optimalGroupMap.put(cycleSubspanGroup, optimalSubGroup);
    }
}
