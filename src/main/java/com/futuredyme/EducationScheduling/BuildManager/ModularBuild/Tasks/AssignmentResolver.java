package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Tasks;

import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;

import java.util.List;
import java.util.function.Function;

public interface AssignmentResolver extends Function<WorkSchemaNodeAssignment, List<WorkSchemaNodeTaskSource>> {

}
