package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskSlicer<T> {
    public List<TaskOffering<T>> getAllTasksFromSource(TaskSource<T> source) {
        ArrayList<TaskOffering<T>> tasks = new ArrayList<>();
        while (!source.getRemainingTokens().isEmpty()) {
            tasks.add(source.getTask());
        }
        return tasks;
    }

    public List<TaskOffering<T>> sliceNextSetOfTasks(List<TaskSource<T>> taskSourceList) {
        int nextTaskSize = taskSourceList.stream().map(TaskSource::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(0);
        if (nextTaskSize==0) return new ArrayList<>();

        return taskSourceList.stream().filter(tTaskSource -> tTaskSource.hasTokensOfSize(nextTaskSize)).map(TaskSource::getTask).toList();
    }
}
