package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.List;
import java.util.function.Function;

public interface WorkSchemaNodeDtoToTaskSourceResolver {

    List<WorkSchemaNodeTaskSource> resolve(Function<WorkSchemaNodeDto, WorkSchemaNodeTaskSource> baseResolverFunction, SchedulingContext schedulingContext, WorkSchemaNodeResolutionState currentPathState);
}
