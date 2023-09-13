package com.futuredyme.Data.HungarianAuction.Elements.RedundantSeeming;

import com.futuredyme.Data.HungarianAuction.Elements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;

import java.util.*;
import java.util.stream.Collectors;

public class TaskPool<T> {

    /**
     * Initialise the TaskPool with all the tasks needed to complete an allocation auction series.
     * The task sources should consume their "lesson/auction tokens" as they generate TaskOfferings -
     * this architecture is superseding the old token entry system.
     * The TaskPool will then be ready to return the batches of tasks in priority order.
     * */
    private final Set<TaskOffering<T>> taskOfferings;

    private final Queue<TaskBatch<T>> taskBatches = new PriorityQueue<>();

    private final Map<Integer, List<List<TaskOffering<T>>>> nestedTaskOfferingListsMap = new HashMap<>();

    public TaskPool(Collection<TaskOffering<T>> taskOfferings) {
        this.taskOfferings = new HashSet<>(taskOfferings);
        sortTasksIntoNestedLists();
        nestedTaskOfferingListsMap.keySet().forEach(this::mapListOfListsToBatches);
    }

    private void mapListOfListsToBatches(Integer integer) {
        nestedTaskOfferingListsMap.get(integer)
                .stream()
                .map(TaskBatch::new)
                .forEach(taskBatches::add);
    }

    private void sortTasksIntoNestedLists() {
        for (TaskOffering<T> task : taskOfferings) {
            int taskSize = task.getEntryTokenSize();
            TaskSource<T> source = task.getTaskSource();
            List<List<TaskOffering<T>>> listOfLists = nestedTaskOfferingListsMap.computeIfAbsent(
                    taskSize,
                    k -> new ArrayList<>()
            );
            if (listOfLists.isEmpty()) {
                listOfLists.add(new ArrayList<>(Collections.singleton(task)));
            } else addToFirstListWithoutThisSource(source, task, listOfLists);
        }
    }

    private void addToFirstListWithoutThisSource(TaskSource<T> source, TaskOffering<T> task, List<List<TaskOffering<T>>> listOfLists) {
        int howManySubLists = listOfLists.size();
        for (int subListIndex = 0; subListIndex < howManySubLists; subListIndex++) {
            List<TaskOffering<T>> sublist = listOfLists.get(subListIndex);
            if (sublistDoesNotContainSource(sublist, source)) {
                sublist.add(task);
                return;
            }
        }
        listOfLists.add(new ArrayList<>(List.of(task)));
    }

    private boolean sublistDoesNotContainSource(List<TaskOffering<T>> sublist, TaskSource<T> source) {
        return sublist.stream().noneMatch(task -> task.getTaskSource().equals(source));
    }

    public boolean hasNextTaskBatch() {
        return (!taskBatches.isEmpty());
    }

    public TaskBatch<T> getNextTaskBatch() {
        return taskBatches.poll();
    }

    public Set<Integer> getTaskSizesSet() {
        return nestedTaskOfferingListsMap.keySet();
    }

    public Set<TaskSource<T>> getSources() {
        return taskOfferings.stream().map(TaskOffering::getTaskSource).collect(Collectors.toSet());
    }
}
