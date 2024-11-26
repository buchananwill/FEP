package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;

import java.util.List;
import java.util.function.BiFunction;

public interface WorkSchemaNodeTaskSourceResolver  {

    List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> baseResolverFunction, AllocationContext allocationContext);
}
