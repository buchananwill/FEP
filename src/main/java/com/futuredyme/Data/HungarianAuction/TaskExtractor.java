package com.futuredyme.Data.HungarianAuction;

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
