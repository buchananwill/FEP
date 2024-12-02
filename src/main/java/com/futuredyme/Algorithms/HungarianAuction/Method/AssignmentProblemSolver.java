package com.futuredyme.Algorithms.HungarianAuction.Method;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DoNothingTask;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;

public interface AssignmentProblemSolver<T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> {
    static <T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> boolean doNothingTaskFilter(Assignment<T, W> assignment) {
        boolean doNothing = assignment.task().getClass().equals(DoNothingTask.class);
        if (doNothing) {
            System.out.println("Removing do nothing!");
        }
        return !doNothing;
    }

    boolean applyAlgorithm();

    Set<Assignment<T, W>> getAssignedTasks();

    double getSumOfAssignmentCosts();

    Viability getViability();
}
