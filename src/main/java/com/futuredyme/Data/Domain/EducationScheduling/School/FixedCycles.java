package com.futuredyme.Data.Domain.EducationScheduling.School;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<WorkProjectSeries> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
