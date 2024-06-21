package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface TaskSourceResolver<T extends TaskSource<T,W>, W extends WorkerGrouping<T, W>> {

    List<TaskSource<T,W>> resolve(Function<WorkSchemaNode, TaskSource<T, W>> resolverFunction, boolean allowBundle);

}
