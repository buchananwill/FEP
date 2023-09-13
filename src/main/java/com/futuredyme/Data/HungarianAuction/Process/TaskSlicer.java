package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class TaskSlicer<T> {
    public List<TaskOffering<T>> getAllTasksFromSource(TaskSource<T> source) {
        ArrayList<TaskOffering<T>> tasks = new ArrayList<>();
        while (!source.getUnfulfilledTokens().isEmpty()) {
            tasks.add(source.getLargestUnallocatedTask());
        }
        return tasks;
    }

    public List<TaskOffering<T>> sliceNextSetOfTasks(List<TaskSource<T>> taskSourceList) {
        List<TaskSource<T>> taskSourcesToSlice = new ArrayList<>(taskSourceList);
        int taskSourceSize = filterSizePriority(taskSourcesToSlice);

        filterQuantityPriority(taskSourcesToSlice, taskSourceSize);

        return taskSourcesToSlice.stream().map(TaskSource::getLargestUnallocatedTask).toList();
    }

    private void filterQuantityPriority(List<TaskSource<T>> taskSourceList, int tokenSize) {
        getPrioritisedSources(
                taskSourceList,
                taskSource -> taskSource.countTokensOfSize(tokenSize),
                Comparator.comparingInt(integer -> integer)
        );
    }

    private int filterSizePriority(List<TaskSource<T>> taskSourceList) {
        return getPrioritisedSources(
                taskSourceList,
                TaskSource::getMaxUnallocatedTokenSize,
                Comparator.comparingInt(integer -> integer)
        );
    }


    private int getPrioritisedSources(List<TaskSource<T>> taskSourceList,
                                      Function<TaskSource<T>, Integer> valueExtractor,
                                      Comparator<Integer> comparator) {
        List<TaskSource<T>> prioritisedSources = new ArrayList<>();
        int best = 0;

        for (TaskSource<T> taskSource : taskSourceList) {
            int currentValue = valueExtractor.apply(taskSource);
            int comparison = comparator.compare(currentValue, best);

            if (comparison > 0) {
                best = currentValue;
                prioritisedSources.clear();
                prioritisedSources.add(taskSource);
            } else if (comparison == 0 && best > 0) {
                prioritisedSources.add(taskSource);
            }
        }

        taskSourceList.clear();
        taskSourceList.addAll(prioritisedSources);

        return best;
    }

}
