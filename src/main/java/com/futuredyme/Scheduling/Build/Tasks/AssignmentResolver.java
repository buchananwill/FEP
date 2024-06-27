package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;

import java.util.List;
import java.util.function.Function;

public interface AssignmentResolver extends Function<WorkSchemaNodeAssignment, List<WorkSchemaNodeTaskSource>> {

}
