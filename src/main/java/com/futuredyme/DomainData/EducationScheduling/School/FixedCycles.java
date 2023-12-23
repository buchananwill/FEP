package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.GenericData.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<ServiceProductCycle> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
