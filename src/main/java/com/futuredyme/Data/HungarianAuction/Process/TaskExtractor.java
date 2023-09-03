package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;

import java.util.ArrayList;
import java.util.List;

public class TaskExtractor<T> {
    public List<TaskOffering<T>> getAllTasksFromSource(TaskSource<T> source) {
        ArrayList<TaskOffering<T>> tasks = new ArrayList<>();
        while (!source.getRemainingTokens().isEmpty()) {
            tasks.add(source.getTask());
        }
        return tasks;
    }
}
