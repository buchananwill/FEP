package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.HungarianAuction.TaskElements.EntryToken;

import java.util.HashMap;
import java.util.Map;

public class FlexibleEntryToken<T>  extends EntryToken<T>{

    public CycleSubspanGroup getOptimalGroup(CycleSubspanGroup cycleSubspanGroup) {
        return optimalGroupMap.get(cycleSubspanGroup);
    }

    private Map<CycleSubspanGroup, CycleSubspanGroup> optimalGroupMap = new HashMap<>();

    public EntryToken<T> getEntryToken() {
        return entryToken;
    }

    private final EntryToken<T> entryToken;


    /**
     * With serial numbers - a traceable audit trail for the allocation process.
     *
     */
    public FlexibleEntryToken(int sizeOfThisToken, EntryToken<T> undersizedEntryToken) {
        super(sizeOfThisToken);
        this.entryToken = undersizedEntryToken;
    }

    public void addOptimalMapping(CycleSubspanGroup cycleSubspanGroup, CycleSubspanGroup optimalGroup) {
        this.optimalGroupMap.put(cycleSubspanGroup, optimalGroup);
    }
}
