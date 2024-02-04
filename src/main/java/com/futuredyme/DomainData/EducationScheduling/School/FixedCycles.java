package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<WorkProjectSeries> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
