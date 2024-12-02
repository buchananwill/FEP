package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface WorkSchemaNodeDtoToTaskSourceResolver {

    List<WorkSchemaNodeTaskSource> resolve(Function<WorkSchemaNodeDto, WorkSchemaNodeTaskSource> baseResolverFunction, AllocationContext allocationContext, WorkSchemaNodeResolutionState currentPathState);
}
