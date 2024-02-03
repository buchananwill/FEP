package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.Generic.Data.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<ServiceProductSeries> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
