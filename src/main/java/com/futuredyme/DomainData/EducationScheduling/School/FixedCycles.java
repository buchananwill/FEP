package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<ServiceProductSeries> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
