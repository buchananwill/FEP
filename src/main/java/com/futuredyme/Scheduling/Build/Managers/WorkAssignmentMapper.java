package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;

public interface WorkAssignmentMapper {

    void assignWork(TaskSourceBoxCache taskSourceBoxCache, PartyBoxCache partyBoxCache);

}
