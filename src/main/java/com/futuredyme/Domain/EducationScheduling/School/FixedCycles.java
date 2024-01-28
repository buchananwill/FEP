package com.futuredyme.Domain.EducationScheduling.School;

import com.futuredyme.Generic.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface FixedCycles {
    Set<ServiceProductSeries> getFixedCycles(KnowledgeLevel knowledgeLevel);
}
