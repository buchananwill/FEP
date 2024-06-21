package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;

import java.util.List;
import java.util.function.Function;

public interface WorkSchemaNodeTaskSourceResolver  {

    List<WorkSchemaNodeTaskSource> resolve(Function<WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, boolean allowBundle);
}
