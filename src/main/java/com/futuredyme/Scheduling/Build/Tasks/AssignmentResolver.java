package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;

import java.util.List;
import java.util.function.Function;

public interface AssignmentResolver extends Function<WorkSchemaNodeAssignment, List<WorkSchemaNodeTaskSource>> {

}
