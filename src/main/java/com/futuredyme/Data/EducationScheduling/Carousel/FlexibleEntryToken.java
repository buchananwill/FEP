package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.HashMap;
import java.util.Map;

public class FlexibleEntryToken<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>>  extends EntryToken<T, W>{

    public CycleSubspanGroup getOptimalGroup(CycleSubspanGroup cycleSubspanGroup) {
        return optimalGroupMap.get(cycleSubspanGroup);
    }

    private Map<CycleSubspanGroup, CycleSubspanGroup> optimalGroupMap = new HashMap<>();

    public EntryToken<T, W> getEntryToken() {
        return entryToken;
    }

    private final EntryToken<T, W> entryToken;


    /**
     * With serial numbers - a traceable audit trail for the allocation process.
     *
     */
    public FlexibleEntryToken(int sizeOfThisToken, EntryToken<T, W> undersizedEntryToken) {
        super(sizeOfThisToken);
        this.entryToken = undersizedEntryToken;
    }

    public void addOptimalMapping(CycleSubspanGroup cycleSubspanGroup, CycleSubspanGroup optimalGroup) {
        this.optimalGroupMap.put(cycleSubspanGroup, optimalGroup);
    }
}
