package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<WorkProjectSeries> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
