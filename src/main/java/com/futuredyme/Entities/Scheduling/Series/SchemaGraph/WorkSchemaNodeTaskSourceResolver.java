package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;

import java.util.List;
import java.util.function.BiFunction;

public interface WorkSchemaNodeTaskSourceResolver  {

    List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> baseResolverFunction, SchedulingContext schedulingContext);
}
